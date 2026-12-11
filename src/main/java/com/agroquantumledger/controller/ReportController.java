package com.agroquantumledger.controller;

import com.agroquantumledger.report.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;

/** Downloadable PDF/Excel reports for the Admin/Inspector module. */
@RestController
@RequestMapping("/admin/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/users/pdf")
    public ResponseEntity<byte[]> usersPdf() {
        ByteArrayOutputStream out = reportService.generateUsersPdfReport();
        return pdfResponse(out, "agroquantum-users-report.pdf");
    }

    @GetMapping("/users/excel")
    public ResponseEntity<byte[]> usersExcel() {
        ByteArrayOutputStream out = reportService.generateUsersExcelReport();
        return excelResponse(out, "agroquantum-users-report.xlsx");
    }

    @GetMapping("/blockchain/pdf")
    public ResponseEntity<byte[]> blockchainPdf() {
        ByteArrayOutputStream out = reportService.generateBlockchainPdfReport();
        return pdfResponse(out, "agroquantum-blockchain-report.pdf");
    }

    @GetMapping("/products/excel")
    public ResponseEntity<byte[]> productsExcel() {
        ByteArrayOutputStream out = reportService.generateProductsExcelReport();
        return excelResponse(out, "agroquantum-products-report.xlsx");
    }

    private ResponseEntity<byte[]> pdfResponse(ByteArrayOutputStream out, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(out.toByteArray());
    }

    private ResponseEntity<byte[]> excelResponse(ByteArrayOutputStream out, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(out.toByteArray());
    }
}
