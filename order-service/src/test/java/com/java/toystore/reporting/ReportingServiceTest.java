package com.java.toystore.reporting;

import com.java.toystore.domain.enums.OrderStatus;
import com.java.toystore.domain.model.Order;
import com.java.toystore.domain.model.OrderItem;
import com.java.toystore.domain.model.Toy;
import com.java.toystore.repository.OrderRepository;
import freemarker.template.Configuration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.StringWriter;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReportingServiceTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void invoiceIsRenderedAndStoredIdempotently() {
        OrderRepository repository = mock(OrderRepository.class);
        Order order = order();
        when(repository.findById(7)).thenReturn(Optional.of(order));
        ReportingService service = service(repository);

        byte[] first = service.invoice(7, "alice", false);
        byte[] second = service.invoice(7, "alice", false);

        assertThat(first).startsWith("%PDF".getBytes());
        assertThat(second).isEqualTo(first);
    }

    @Test
    void csvContainsHeaderAndEscapedOrderData() throws Exception {
        OrderRepository repository = mock(OrderRepository.class);
        when(repository.findAllWithItems()).thenReturn(List.of(order()));
        ReportingService service = service(repository);
        StringWriter output = new StringWriter();

        service.ordersCsv(output);

        assertThat(output.toString()).contains("order_id,customer,status");
        assertThat(output.toString()).contains("\"alice\"");
        assertThat(output.toString()).contains("\"Puzzle\"");
    }

    @Test
    void pdfReportRejectsTooManyOrders() {
        OrderRepository repository = mock(OrderRepository.class);
        when(repository.findAllWithItems()).thenReturn(List.of(order(), order()));
        ReportingService service = service(repository);
        ReflectionTestUtils.setField(service, "maxRecords", 1);

        assertThatThrownBy(service::ordersPdf)
                .isInstanceOf(ReportLimitExceededException.class);
    }

    private ReportingService service(OrderRepository repository) {
        Configuration configuration = new ReportingConfiguration().freemarkerConfiguration();
        return new ReportingService(repository, configuration,
                new ReportExportStore(temporaryDirectory.toString()));
    }

    private Order order() {
        Toy toy = new Toy();
        toy.setSku("PUZ-1");
        toy.setName("Puzzle");
        toy.setPrice(new BigDecimal("12.50"));
        Order order = new Order();
        order.setId(7);
        order.setCustomerUsername("alice");
        order.setStatus(OrderStatus.CONFIRMED);
        order.setCreatedAt(OffsetDateTime.parse("2026-01-01T10:00:00+02:00"));
        order.setTotalPrice(new BigDecimal("25.00"));
        OrderItem item = new OrderItem();
        item.setToy(toy);
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("12.50"));
        order.addItem(item);
        return order;
    }
}
