package com.agroquantumledger.entity;

/**
 * Supported system roles. Each maps to a Spring Security authority ROLE_&lt;name&gt;.
 *
 * FARMER and CUSTOMER accounts are publicly self-registerable and active immediately.
 * DISTRIBUTOR and RETAILER accounts can self-register but require admin approval.
 * ADMIN has no registration path at all — a single account is seeded on first startup
 * (see DataSeeder / app.admin.default-email / app.admin.default-password).
 *
 * PROCESSOR was merged into DISTRIBUTOR (a distributor now both processes incoming
 * harvested crops and ships them) and INSPECTOR was merged into ADMIN.
 */
public enum Role {
    ADMIN,
    FARMER,
    DISTRIBUTOR,
    RETAILER,
    CUSTOMER
}
