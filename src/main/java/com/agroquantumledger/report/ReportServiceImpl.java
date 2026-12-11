package com.agroquantumledger.report;

import com.agroquantumledger.entity.BlockchainBlock;
import com.agroquantumledger.entity.Product;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.repository.BlockchainBlockRepository;
import com.agroquantumledger.repository.ProductRepository;
import com.agroquantumledger.repository.UserRepository;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generates simple, dependency-light PDF and Excel reports for the Admin/Inspector module.
 * PDF generation intentionally sticks to the core Document/Paragraph API (no tables/fonts
 * customization) to stay stable across iText major versions; Excel uses standard POI SS APIs.
 */
@Service
public class ReportServiceImpl implements ReportService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final UserRepository userRepository;
    private final BlockchainBlockRepository blockchainBlockRepository;
    private final ProductRepository productRepository;

    public ReportServiceImpl(UserRepository userRepository, BlockchainBlockRepository blockchainBlockRepository,
                              ProductRepository productRepository) {
        this.userRepository = userRepository;
        this.blockchainBlockRepository = blockchainBlockRepository;
        this.productRepository = productRepository;
    }

    @Override
    public ByteArrayOutputStream generateUsersPdfReport() {
        List<User> users = userRepository.findAll();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (PdfDocument pdfDoc = new PdfDocument(new PdfWriter(out));
             Document document = new Document(pdfDoc)) {

            document.add(new Paragraph("AgroQuantum Ledger — User Report").setBold().setFontSize(18));
            document.add(new Paragraph("Generated: " + java.time.LocalDateTime.now().format(FMT)));
            document.add(new Paragraph(" "));

            for (User u : users) {
                String line = String.format(
                        "#%d  |  %s  |  %s  |  Role: %s  |  Org: %s  |  Status: %s",
                        u.getId(), u.getFullName(), u.getEmail(), u.getRole(),
                        u.getOrganization() == null ? "-" : u.getOrganization(),
                        u.isEnabled() ? "Active" : "Disabled");
                document.add(new Paragraph(line).setFontSize(10));
            }

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Total users: " + users.size()).setBold());
        }
        return out;
    }

    @Override
    public ByteArrayOutputStream generateBlockchainPdfReport() {
        List<BlockchainBlock> blocks = blockchainBlockRepository.findAllByOrderByBlockIdAsc();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (PdfDocument pdfDoc = new PdfDocument(new PdfWriter(out));
             Document document = new Document(pdfDoc)) {

            document.add(new Paragraph("AgroQuantum Ledger — Blockchain Audit Report").setBold().setFontSize(18));
            document.add(new Paragraph("Generated: " + java.time.LocalDateTime.now().format(FMT)));
            document.add(new Paragraph(" "));

            for (BlockchainBlock b : blocks) {
                document.add(new Paragraph(
                        "Block #" + b.getBlockId() + "  |  " + b.getTimestamp() + "  |  " + b.getTransactionType()
                ).setBold().setFontSize(11));
                document.add(new Paragraph(
                        "Product: " + b.getProductCode() + "   By: " + b.getUser().getFullName() +
                                " (" + b.getUserRole() + ")   Status: " + b.getStatus()
                ).setFontSize(9));
                document.add(new Paragraph("Hash: " + b.getCurrentHash()).setFontSize(8));
                document.add(new Paragraph("Prev: " + b.getPreviousHash()).setFontSize(8));
                document.add(new Paragraph(" "));
            }

            document.add(new Paragraph("Total blocks: " + blocks.size()).setBold());
        }
        return out;
    }

    @Override
    public ByteArrayOutputStream generateUsersExcelReport() {
        List<User> users = userRepository.findAll();
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Users");

            String[] headers = {"ID", "Full Name", "Email", "Mobile", "Role", "Organization", "State", "Country", "Status"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            int rowIdx = 1;
            for (User u : users) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(u.getId());
                row.createCell(1).setCellValue(nullSafe(u.getFullName()));
                row.createCell(2).setCellValue(nullSafe(u.getEmail()));
                row.createCell(3).setCellValue(nullSafe(u.getMobileNumber()));
                row.createCell(4).setCellValue(u.getRole() != null ? u.getRole().name() : "");
                row.createCell(5).setCellValue(nullSafe(u.getOrganization()));
                row.createCell(6).setCellValue(nullSafe(u.getState()));
                row.createCell(7).setCellValue(nullSafe(u.getCountry()));
                row.createCell(8).setCellValue(u.isEnabled() ? "Active" : "Disabled");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate users Excel report", e);
        }
    }

    @Override
    public ByteArrayOutputStream generateProductsExcelReport() {
        List<Product> products = productRepository.findAll();
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Products");

            String[] headers = {"ID", "Product Code", "Batch Number", "Stage", "Current Holder", "Price", "Available"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            int rowIdx = 1;
            for (Product p : products) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(p.getId());
                row.createCell(1).setCellValue(nullSafe(p.getProductCode()));
                row.createCell(2).setCellValue(p.getHarvest() != null ? nullSafe(p.getHarvest().getBatchNumber()) : "");
                row.createCell(3).setCellValue(p.getCurrentStage() != null ? p.getCurrentStage().name() : "");
                row.createCell(4).setCellValue(nullSafe(p.getCurrentHolderEmail()));
                row.createCell(5).setCellValue(p.getPrice() != null ? p.getPrice() : 0d);
                row.createCell(6).setCellValue(Boolean.TRUE.equals(p.getAvailable()) ? "Yes" : "No");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate products Excel report", e);
        }
    }

    private String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
