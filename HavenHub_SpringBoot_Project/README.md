# HavenHub - Apartment Management System

This project contains the HavenHub browser dashboard and a Spring Boot 3 / Java 25 / Maven REST API scaffold.

## Included updates

### Resident payment submission
- Residents open **Rent & Payments** and select **Submit payment** for a rent due.
- The form captures amount paid, payment method, transaction / receipt reference and payment date.
- The payment changes to **Submitted** and an admin notification is created.
- Admins can verify a submitted payment as **Paid** or mark it **Rejected**. Residents see the updated status in their payment history and notifications.
- Payment records remain available when a resident vacates a flat.

### Admin flat management
- Admins can add and edit flat number, floor, BHK type and monthly rent.
- Admins can assign an existing resident to a flat.
- **Mark vacant** clears the resident assignment and deactivates that resident's demo login. The payment history is not deleted.
- An occupied flat cannot be deleted. Mark it vacant first, then use **Delete**.
- Residents do not see the Flats workspace and the flat-management functions check the current demo role.

## Run the browser dashboard
1. Open `frontend/index.html` in a browser, or use VS Code Live Server.
2. Demo admin: `admin@havenhub.com` / `admin123`.
3. Demo resident: `resident@havenhub.com` / `resident123`.
4. Admin: open **Flats** to edit, vacate or delete units; open **Rent & Payments** to create dues and review submissions.
5. Resident: open **Rent & Payments** and submit the payment details for a due.

The browser demo stores its data in that browser's `localStorage`. Use the browser's developer tools / Application / Local Storage to reset `havenhub_db` if you want to restore the original sample data. The browser dashboard is not yet wired to the Spring Boot REST API; its demo changes do not automatically persist to MySQL or synchronize across different computers.

## Run the Spring Boot backend
1. Install JDK 25, Maven 3.9.15+ and MySQL.
2. Create a MySQL database/user and update `backend/src/main/resources/application.properties` with your database credentials.
3. Open a terminal in `backend` and run `mvn spring-boot:run`.
4. API base URL: `http://localhost:8080`.

### Relevant REST endpoints
- `GET /api/payments` — list payment records (admin use).
- `POST /api/payments/submit` — submit a payment record; required fields: `residentName`, `flatNumber`, `amount`, `month`, `method`, `reference`, `paymentDate`.
- `GET /api/payments/resident/{residentName}` — retrieve payment records for a resident.
- `PATCH /api/payments/{id}/review?status=Paid` or `status=Rejected` — review a submitted payment.
- `GET /api/flats` — list flats.
- `PUT /api/flats/{id}` — edit a flat.
- `PATCH /api/flats/{id}/vacate` — mark a flat vacant and clear its resident name.
- `DELETE /api/flats/{id}` — delete a flat only after it is vacant.

## Important security and integration note

The included frontend is a localStorage demo, not a production authentication system. Its role checks are for demonstrating the workflow and can be bypassed by a technically capable user. The REST API is also a CRUD scaffold and does **not** yet enforce authenticated resident/admin roles. Before real use, integrate the frontend with the API and add Spring Security authentication, password hashing, server-side role/ownership authorization, DTO validation, audit logs, HTTPS and secure secrets management. Payment records are proof/receipt tracking only; no UPI or payment gateway is connected.
