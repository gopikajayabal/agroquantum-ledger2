# AgroQuantum Ledger

A Secure and Intelligent Agriculture Supply Chain Using Blockchain and Post-Quantum Cryptography.

Java 17 · Spring Boot 3 · Spring Security · Spring Data JPA · Thymeleaf · Bootstrap 5 · MySQL 8 · Bouncy Castle PQC (ML-KEM / ML-DSA) · ZXing QR · Chart.js

---

## 1. What's implemented vs. what follows the same pattern

This is a real, runnable Spring Boot application — not placeholder text. Given the scope of the original
specification (dozens of pages, 7 roles, PDF/Excel reporting, fraud detection, 10+ UML diagrams), it was built
in two tiers:

**Fully implemented, end-to-end, wired to the blockchain and PQC layers:**
- Authentication: farmer/customer registration is immediate; distributor/retailer registration waits for admin
  approval. All registrations auto-generate ML-KEM + ML-DSA key pairs; includes login, logout, forgot/reset password,
  profile, change password, and role-based redirect after login
- Farmer: farm registration → crop registration → harvest recording → auto-generated traceable Product + QR code
  → signed blockchain block
- Distributor purchase requests for harvested products, with farmer approval/decline before processing and
  blockchain-recorded approvals
- Distributor shipments are assigned to a selected active retailer; only that retailer can see and receive the
  delivered product into inventory
- Processor: incoming crops → process (cleaning/sorting/packaging/quality/expiry) → signed blockchain block,
  with chain-integrity verification before allowing the update
- Distributor: approved harvests → process → assign a retailer while shipping (vehicle/driver/GPS/destination) →
  mark delivered → signed blockchain block naming the recipient retailer
- Retailer: available deliveries → receive into inventory (unit price/stock/shelf) → request a customer sale
  for a chosen quantity with the total calculated from unit price → deduct stock on customer confirmation
  → signed blockchain block containing quantity and sale total
- Customer: search available products, scan/open a product's public trace page, submit ratings & feedback
- Admin/Inspector: dashboard with live stats + chart, user management (enable/disable), pending-approval queue,
  blockchain explorer (full chain + per-product history + live re-validation), audit log viewer
- Distributor and retailer applicants can register at `/register`; admins review and approve them from the pending-approval queue
- Public, no-login QR landing page (`/product/trace/{code}`) showing the complete farm-to-shelf journey and
  authenticity status
- Blockchain engine: SHA-256 hashing, previous-hash chaining, ML-DSA signing on every block, full-chain
  validation (hash-link integrity + signature verification)
- Security: BCrypt, Spring Security role-based access control for all 7 roles, JWT support for API-style/bearer
  callers, CSRF, session-fixation protection, global exception handler with friendly error pages

**Implemented as a working skeleton you can extend (same layered pattern, ready to fill in):**
- Inspector-specific views currently reuse the Admin dashboard (`/inspector/dashboard` → same template) — split
  it out once you decide what should differ
- PDF/Excel export (`itext7-core` and `poi-ooxml` are already in `pom.xml`; add a `report` package service calling
  them following the same Controller → Service → Repository pattern used everywhere else)
- Email delivery for the password-reset link (currently logged to the console/log file — swap in `spring-boot-starter-mail`)
- Fraud-detection dashboard and system settings screens

Every module — implemented or not — follows the identical architecture, so extending the skeleton means adding
one Service + one Controller + a couple of Thymeleaf pages, exactly like `ProcessorService`/`ProcessorController`.

---

## 2. Architecture

```
Browser
  │
  ▼
Thymeleaf (Bootstrap 5, Chart.js, ZXing-generated QR images)
  │
  ▼
Spring MVC Controller  (controller package)
  │
  ▼
Service Layer          (service / service.impl)
  │
  ▼
Blockchain Service      (blockchain package: hash → ML-DSA sign → verify → chain → persist)
  │
  ▼
PQC Service              (pqc package: ML-KEM key exchange, ML-DSA signatures via Bouncy Castle)
  │
  ▼
Repository Layer        (Spring Data JPA)
  │
  ▼
MySQL 8
  │
  ▼
Private Blockchain (blockchain_blocks table, hash-linked + digitally signed)
```

### Package layout
```
com.agroquantumledger
├── config          Spring Security, MVC/static-resource config
├── security        JWT, CustomUserDetails(Service), role-based login redirect
├── controller       one per module (Auth, Farmer, Processor, Distributor, Retailer, Customer, Admin, Blockchain, Product, Dashboard, Home)
├── service / service.impl   business logic, one interface + impl per domain
├── repository        Spring Data JPA interfaces
├── entity             JPA entities
├── dto                 form-backing objects
├── blockchain          BlockchainService, TransactionRequest
├── pqc                  MlKemService, MlDsaService, PqcKeyPair
├── qr                    QrCodeService (ZXing)
├── dashboard             DashboardService + DashboardStats
├── exception              custom exceptions + GlobalExceptionHandler
└── util                    HashUtil (SHA-256)
```

### Entity-relationship overview
```mermaid
erDiagram
    USER ||--o{ FARM : owns
    USER ||--|| MLKEM_KEY : has
    USER ||--|| MLDSA_KEY : has
    FARM ||--o{ CROP : grows
    CROP ||--o{ HARVEST : yields
    HARVEST ||--|| PRODUCT : "becomes"
    PRODUCT ||--o{ PROCESSING : "processed by"
    PRODUCT ||--o{ TRANSPORTATION : "shipped via"
    PRODUCT ||--o{ RETAIL_INVENTORY : "stocked as"
    PRODUCT ||--o{ FEEDBACK : receives
    PRODUCT ||--o{ BLOCKCHAIN_BLOCK : "traced by (productCode)"
    USER ||--o{ BLOCKCHAIN_BLOCK : signs
```

### Blockchain transaction sequence
```mermaid
sequenceDiagram
    participant U as User (any role)
    participant C as Controller
    participant S as Domain Service
    participant B as BlockchainService
    participant P as MlDsaService
    participant R as BlockchainBlockRepository
    U->>C: Submit form (e.g. record harvest)
    C->>S: service.recordX(...)
    S->>B: submitTransaction(TransactionRequest)
    B->>B: validate() + build canonical payload
    B->>B: SHA-256 hash
    B->>P: sign(privateKey, hash)
    P-->>B: ML-DSA signature
    B->>P: verify(publicKey, hash, signature)
    P-->>B: true
    B->>R: save(BlockchainBlock)
    R-->>B: persisted block
    B-->>S: BlockchainBlock
    S-->>C: domain entity
    C-->>U: redirect + success message
```

---

## 3. Running locally

### Zero-setup demo (H2 in-memory, no MySQL needed)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
Visit `http://localhost:8080`. An H2 console is available at `/h2-console` (JDBC URL `jdbc:h2:mem:agroquantum`).

### With MySQL 8
1. Install MySQL 8 and make sure it's running on `localhost:3306`.
2. Edit `src/main/resources/application.properties` if your username/password differ from `root`/`root`
   (the schema `agroquantum_ledger` is created automatically thanks to `createDatabaseIfNotExist=true`).
3. Run:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```
4. Hibernate (`ddl-auto=update`) creates all tables on first boot. `sql/schema.sql` documents the resulting
   schema for teams that prefer Flyway/Liquibase-managed migrations instead.

### IntelliJ IDEA / Eclipse
Import as a Maven project, let it download dependencies, and run `AgroQuantumLedgerApplication`. Add
`-Dspring-boot.run.profiles=dev` as a VM/program argument if you want the zero-setup H2 mode.

### Admin account
The application seeds its first admin account on startup using `app.admin.default-email` and
`app.admin.default-password` from `application.properties`. Set secure values for both before deployment; admin
accounts cannot be created through public registration.

---

## 4. Security notes for production hardening

- `app.jwt.secret` in `application.properties` is a placeholder — replace it with a securely generated secret
  (e.g. from a vault) before deploying.
- Private key material (`mlkem_keys.private_key_base64`, `mldsa_keys.private_key_base64`) is stored in the
  database in this reference implementation for simplicity. For production, move private keys into an HSM or
  encrypt them at rest with a key-management service, and only ever decrypt in memory at sign-time.
- The password-reset token store in `AuthServiceImpl` is in-memory for the demo. Swap it for a persisted,
  expiring table plus real email delivery.
- `maximumSessions(1)` in `SecurityConfig` enforces single-session login; adjust to your requirements.

---

## 5. Tech stack recap

| Layer | Technology |
|---|---|
| Language/runtime | Java 17 |
| Framework | Spring Boot 3.3, Spring MVC, Spring Security, Spring Data JPA |
| Templating | Thymeleaf + Spring Security Thymeleaf extras |
| Database | MySQL 8 (H2 for the `dev` profile) |
| ORM | Hibernate |
| Build | Maven |
| Boilerplate | Plain Java (explicit getters/setters/constructors — no Lombok, no annotation-processor dependency) |
| Password hashing | BCrypt (strength 12) |
| Stateless auth | JWT (`jjwt`) |
| Post-quantum crypto | Bouncy Castle `bcprov-jdk18on` / `bcpkix-jdk18on` — ML-KEM-768, ML-DSA-65 |
| Hashing | SHA-256 (`java.security.MessageDigest`) |
| QR codes | ZXing `core` + `javase` |
| Reports (wired, not yet used) | iText 7, Apache POI |
| Charts | Chart.js |
| CSS framework | Bootstrap 5 + Bootstrap Icons |
