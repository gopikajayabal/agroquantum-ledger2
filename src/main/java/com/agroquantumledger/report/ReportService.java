package com.agroquantumledger.report;

import java.io.ByteArrayOutputStream;

/** Generates downloadable PDF and Excel reports for the Admin/Inspector module. */
public interface ReportService {

    ByteArrayOutputStream generateUsersPdfReport();

    ByteArrayOutputStream generateUsersExcelReport();

    ByteArrayOutputStream generateBlockchainPdfReport();

    ByteArrayOutputStream generateProductsExcelReport();
}
