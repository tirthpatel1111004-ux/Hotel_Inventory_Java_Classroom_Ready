# Hotel Inventory Management System — COMP-296

A small **Java web application** for hotel staff and managers. Open it in **Visual Studio Code**.

## Technology

| Layer | Technology | File to demonstrate |
|---|---|---|
| Browser screens | HTML | `client/*.html` |
| Browser styling | CSS | `client/css/style.css` |
| Browser interactions | JavaScript | `client/js/*.js` |
| Web server | Java built-in HTTP Server | `server/src/hotel/Main.java` |
| HTTP routes | Java | `server/src/hotel/Router.java` |
| Business logic | Java | `server/src/hotel/auth`, `inventory`, `report`, `user` |
| Database operations | Java JDBC | `server/src/hotel/data/MySqlRepository.java` |
| SQL schema | MySQL | `database/schema.sql` |
| Editor | Visual Studio Code | `.vscode/launch.json` |

This is a **web application**, **not JavaFX**, and does not use Node.js or Python.

## Start the website in VS Code — demo mode

**Recommended if Java Language Support crashes:** Go to **Terminal → Run Task → Start Hotel Inventory Website**. This bypasses the Java extension, checks your JDK, compiles the code, and starts the server. See `START_HERE.md`.

### Java Run and Debug (optional)


1. Install **JDK 17+** and VS Code's **Extension Pack for Java**.
2. Open this **entire extracted project folder** in VS Code (the folder containing `client`, `server`, `database`).
3. Select **Run and Debug** → **Run Hotel Inventory Website (Java)**, or open `server/src/hotel/Main.java` and click **Run**.
4. Read the address after `OPEN IN SAFARI` in the VS Code terminal/debug console.
5. Open that address, usually **http://localhost:5000**, in Safari.
6. Do not stop the Java run session while visiting the webpage.

**Classroom demo credentials** (demo mode only):

| Role | Employee ID | Password |
|---|---|---|
| Manager | `Tirth Patel` | `Tirth@1104` |
| Staff | `Staff` | `Staff2026` |

**Demo mode uses temporary memory.** Changes do **not** survive a server restart. This is useful for testing the website without setting up MySQL, but it is **not evidence that MySQL is connected**.

## MySQL mode — persistent records

1. Install/start MySQL Server, and open MySQL Workbench.
2. Run `database/schema.sql` to create the `hotel_inventory` database and its four tables (including activity history).
3. Download **MySQL Connector/J** and put the JDBC `.jar` into this project's `lib/` folder. Do not rename the file. The VS Code Java project settings include `lib/**/*.jar` on its classpath.
4. Set the environment variables in your local Run Configuration or shell (not in a file committed to GitHub):

   - `HOTEL_DB_MODE=mysql`
   - `HOTEL_DB_URL=jdbc:mysql://localhost:3306/hotel_inventory`
   - `HOTEL_DB_USER=<your MySQL user>`
   - `HOTEL_DB_PASSWORD=<your MySQL password>`

5. **For a local classroom demo only**, you may temporarily set `HOTEL_SEED_DEMO_USERS=true` on the **first** MySQL run to create the two sample accounts shown above if the user table is empty. Then remove this setting and change those passwords before using real data.
6. Start `hotel.Main` again and verify the terminal shows `Database mode: MYSQL`.
7. Add an item, restart the server and sign back in. The item should still be there. This verifies **persistent MySQL storage**, not just demo data.

**Note:** MySQL Server and Connector/J are not bundled. The provided code compiles in demo mode without them, but MySQL mode requires your local MySQL installation and credentials.

## Demo workflow (what to show your professor)

| Webpage/action | Browser code | Java service | Storage method |
|---|---|---|---|
| Login | `login.html`, `js/login.js` | `AuthService.login` | `findUser` |
| View/search inventory | `inventory.html` / `search.html`, `js/inventory.js` | `InventoryService.view` | `items` |
| Update quantity | `quantity.html`, `js/inventory.js` | `InventoryService.update` | `updateQuantity` |
| Low-stock list | `low-stock.html`, `js/low-stock.js` | `InventoryService.view` | `items` |
| Manager add/edit item | `manage-items.html`, `js/manage-items.js` | `InventoryService.add/edit` | `addItem/editItem` |
| Manager reports | `reports.html`, `js/reports.js` | `ReportService.summary` | `items` |
| Employee accounts | `employees.html`, `js/employees.js` | `EmployeeService.create` | `addUser` |

Every browser request reaches **`Router.java`**, which calls a service. The service calls `Repository.java` operations, implemented by either `DemoRepository.java` or `MySqlRepository.java`.

**Permissions:** Staff can view/search/update stock and see low-stock items. Managers can also add/edit items, view reports, create employee accounts, review activity history and download CSV exports. Manager-only APIs and pages check permissions on the Java server.

## GitHub

This ZIP is a finished *local project artifact*. It is **not automatically pushed to GitHub**. In VS Code, copy its contents into your existing cloned repository, review **Source Control → Changes**, commit, and **Push**. Do not commit passwords, `.env` files, database exports, or `*.jar` binaries.

## Troubleshooting

- **Cannot connect in Safari:** Open `Main.java` and run it; don't run `Router.java` or service classes individually. Use the printed address (ports 5000–5004 are attempted).
- **`Open the whole project folder` error:** Open the top-level project folder, not `server` alone.
- **`No suitable driver` / driver class not found:** Add MySQL Connector/J to `lib/` and VS Code classpath.
- **Access denied for user:** Verify MySQL user/password and database privileges.
- **Manager page forbidden:** Sign in with a manager account.

## November 30 project update

- New dashboard with live counts, low-stock overview and quick actions.
- Left navigation, separate View/Search/Update pages and Back to Dashboard links.
- Manager activity history and CSV exports for activity and inventory.
- Demo-mode integration checks passed. MySQL connection, persistence checks and full browser testing remain pending. Apply the updated schema before using MySQL.
- Demo activity records, like inventory changes, reset on restart.

## Advanced edition

The November 30 updated project is the baseline. This edition adds inventory category/status filters, sorting, ten-item pagination, stock receiving/issuing with quantity preview, dashboard category and stock health charts, reorder-to-minimum suggestions and printable reports. It preserves all nine pages, role permissions, CSV exports and the original startup task. Stock receiving/issuing uses the existing absolute-quantity endpoint; the client checks for stale stock before submitting, but simultaneous writes are not atomic. Demo data resets when the server restarts. MySQL persistence and browser rendering on the user's Mac remain unverified.

## Stock Orders extension
Managers can open Stock Orders from the sidebar or use Order now in the dashboard recommendations or Low Stock page. An item is eligible when its stock is below minimum or zero. The suggested amount is the shortfall (at least one unit). Enter a supplier and quantity to create an internal order. Only one open order per item is allowed. Receiving an open order adds its entire quantity to stock exactly once; cancelling does not change inventory. Staff can see shortages but must contact a manager to order. Orders are not transmitted to suppliers automatically and there is no payment integration. Demo orders reset when the server stops. For MySQL, rerun database/schema.sql to create the new stock_orders table before launching. Live MySQL testing is still pending.

Run tests/order_integration.py against a fresh demo server (or after demo_integration.py) to verify the order lifecycle. Use a new demo server for each repeated test run.
