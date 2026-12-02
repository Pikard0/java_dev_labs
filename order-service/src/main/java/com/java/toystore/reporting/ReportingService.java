package com.java.toystore.reporting;

import com.java.toystore.domain.model.Order;
import com.java.toystore.domain.model.OrderItem;
import com.java.toystore.repository.OrderRepository;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportingService {

    private final OrderRepository orderRepository;
    private final Configuration freemarkerConfiguration;
    private final ReportExportStore exportStore;

    @Value("${toy-store.reporting.max-records:1000}")
    private int maxRecords;

    @Transactional(readOnly = true)
    public byte[] invoice(Integer orderId, String username, boolean admin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Замовлення не знайдено: " + orderId));
        if (!admin && !order.getCustomerUsername().equals(username)) {
            throw new org.springframework.security.access.AccessDeniedException("Немає доступу до замовлення");
        }
        return exportStore.getOrCreate("invoice-" + orderId, () -> render("invoice.ftlh", invoiceModel(order)));
    }

    @Transactional(readOnly = true)
    public byte[] ordersPdf() {
        List<Order> orders = orderRepository.findAllWithItems();
        ensureWithinLimit(orders.size());
        return exportStore.getOrCreate("orders-report-" + orders.size(),
                () -> render("orders-report.ftlh", ordersModel(orders)));
    }

    @Transactional(readOnly = true)
    public void ordersCsv(java.io.Writer writer) throws IOException {
        List<Order> orders = orderRepository.findAllWithItems();
        writer.write("order_id,customer,status,created_at,sku,toy,quantity,unit_price,line_total\n");
        orders.stream().flatMap(order -> order.getItems().stream().map(item -> csvRow(order, item)))
                .forEach(row -> {
                    try {
                        writer.write(row);
                        writer.write("\n");
                    } catch (IOException exception) {
                        throw new ReportGenerationException("Не вдалося сформувати CSV", exception);
                    }
                });
        writer.flush();
    }

    private void ensureWithinLimit(int count) {
        if (count > maxRecords) {
            throw new ReportLimitExceededException(maxRecords);
        }
    }

    private Map<String, Object> invoiceModel(Order order) {
        Map<String, Object> invoice = new HashMap<>();
        invoice.put("number", order.getId());
        invoice.put("customer", order.getCustomerUsername());
        invoice.put("createdAt", order.getCreatedAt().toString());
        invoice.put("status", order.getStatus());
        invoice.put("items", order.getItems().stream().map(this::itemModel).toList());
        invoice.put("total", order.getTotalPrice());
        return Map.of("invoice", invoice);
    }

    private Map<String, Object> ordersModel(List<Order> orders) {
        return Map.of("generatedAt", OffsetDateTime.now().toString(), "orders", orders.stream().map(order -> {
            Map<String, Object> model = new HashMap<>();
            model.put("id", order.getId());
            model.put("customer", order.getCustomerUsername());
            model.put("createdAt", order.getCreatedAt().toString());
            model.put("status", order.getStatus());
            model.put("total", order.getTotalPrice());
            return model;
        }).toList());
    }

    private Map<String, Object> itemModel(OrderItem item) {
        return Map.of("name", item.getToy().getName(), "quantity", item.getQuantity(),
                "unitPrice", item.getUnitPrice(), "lineTotal", item.lineTotal());
    }

    private String csvRow(Order order, OrderItem item) {
        return String.join(",", csv(order.getId()), csv(order.getCustomerUsername()),
                csv(order.getStatus().name()), csv(order.getCreatedAt()), csv(item.getToy().getSku()),
                csv(item.getToy().getName()), csv(item.getQuantity()), csv(item.getUnitPrice()), csv(item.lineTotal()));
    }

    private String csv(Object value) {
        return "\"" + String.valueOf(value).replace("\"", "\"\"") + "\"";
    }

    private byte[] render(String templateName, Map<String, Object> model) {
        try {
            Template template = freemarkerConfiguration.getTemplate(templateName);
            StringWriter html = new StringWriter();
            template.process(model, html);
            ByteArrayOutputStream pdf = new ByteArrayOutputStream();
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html.toString(), URI.create("classpath:/templates/reports/").toString());
            builder.useFont(() -> getClass().getResourceAsStream("/fonts/Arial.ttf"), "Arial");
            builder.toStream(pdf);
            builder.run();
            return pdf.toByteArray();
        } catch (IOException | TemplateException exception) {
            throw new ReportGenerationException("Не вдалося сформувати PDF-звіт", exception);
        }
    }
}
