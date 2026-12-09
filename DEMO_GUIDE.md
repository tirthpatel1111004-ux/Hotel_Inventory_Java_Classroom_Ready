# 5-minute class demonstration

**Before class:** Start `hotel.Main` in VS Code. Keep Java process running. Open Safari using the URL shown in the VS Code output. Keep VS Code and Safari side by side.

1. **Architecture:** "This is a web application. Safari displays HTML/CSS/JavaScript. Java's HTTP Server receives requests. A Java service handles each operation. The repository stores the data in demo memory or MySQL via JDBC."
2. **Login:** Use the manager demo account. In VS Code show `client/js/login.js` → `Router.java` (`/api/login`) → `AuthService.java` → `Repository.findUser`.
3. **Inventory:** Open Search Inventory from the sidebar. Search for `Coffee`. Show `client/js/inventory.js` → `/api/inventory` → `InventoryService.view` → `Repository.items`.
4. **Quantity:** Open Update Quantity from the sidebar. Change `Coffee Cups` to 10; visit Low Stock. Show `/api/quantity` → `InventoryService.update` → `Repository.updateQuantity`.
5. **Manager:** Add a hotel supply and edit it. Show `client/js/manage-items.js` → `/api/items/add` or `/api/items/edit` → `InventoryService`.
6. **Reports:** Open reports, show totals; point to `ReportService.summary`.
7. **Employee accounts:** Open Employee Accounts; create a test staff account; point to `EmployeeService.create`.
8. **Role checking:** Logout and sign in as Staff. Manager-only functions do not appear. The Java router also blocks manager APIs with HTTP 403.
9. **Persistence demonstration:** If `HOTEL_DB_MODE=MYSQL`, restart the Java process and show saved records remain. If `DEMO`, say explicitly "This version is running with temporary demo data; MySQL is configured separately."

**If asked "which server?"** Java's built-in `com.sun.net.httpserver.HttpServer` in `Main.java`.

**If asked "which database?"** MySQL schema in `database/schema.sql`, accessed by JDBC via `MySqlRepository.java` when configured. Demo mode uses `DemoRepository.java` and does not connect to MySQL.

**If asked "how is the frontend connected?"** `fetch` calls in `client/js` send requests to endpoints in `Router.java`. The route calls a Java service and returns JSON to the browser.

**New features:** Use Back to Dashboard on each feature page. As manager, open Activity History after updating stock or creating an account. Download activity CSV from that page and inventory CSV from Reports.
