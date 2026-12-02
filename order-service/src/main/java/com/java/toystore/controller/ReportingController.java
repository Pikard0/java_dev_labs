package com.java.toystore.controller;

import com.java.toystore.reporting.ReportingService;
import com.java.toystore.security.CurrentUser;
import com.java.toystore.validation.AdminEndpoint;
import com.java.toystore.web.CurrentUserParam;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ReportingController {

    private final ReportingService reportingService;

    @GetMapping("/orders/{id}/invoice")
    public ResponseEntity<byte[]> invoice(@PathVariable Integer id, @CurrentUserParam CurrentUser user) {
        byte[] pdf = reportingService.invoice(id, user.username(), user.hasRole("ADMIN"));
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename("invoice-" + id + ".pdf").build().toString())
                .body(pdf);
    }

    @GetMapping("/admin/reports/orders.pdf")
    @AdminEndpoint
    public ResponseEntity<byte[]> ordersPdf() {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("orders-report.pdf").build().toString())
                .body(reportingService.ordersPdf());
    }

    @GetMapping("/admin/reports/orders.csv")
    @AdminEndpoint
    public ResponseEntity<StreamingResponseBody> ordersCsv() {
        StreamingResponseBody body = output -> {
            OutputStreamWriter writer = new OutputStreamWriter(output, StandardCharsets.UTF_8);
            reportingService.ordersCsv(writer);
        };
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("orders.csv").build().toString())
                .body(body);
    }
}
