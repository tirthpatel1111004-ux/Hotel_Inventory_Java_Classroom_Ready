# START HERE — Hotel Inventory Website

This is the updated Java web app, with a VS Code task that does not use the crashing Java Language Support extension to run the server.

## In VS Code (recommended)

1. Extract the ZIP. Open the **Hotel_Inventory_Advanced** folder (not `client` or `server`) in VS Code.
2. Choose **Terminal → Run Task... → Start Hotel Inventory Website**.
3. Leave the integrated terminal open. It compiles all Java source files and starts `hotel.Main`.
4. In Safari open the URL printed after **OPEN IN SAFARI**. Normally this is `http://localhost:5000`, but port 5001–5004 may be selected automatically.
5. To stop the server, click the terminal, press **Control+C**.

Alternative: double-click **Start Hotel Inventory.command** in Finder. If macOS blocks it, use the VS Code task instead.

## Important JDK requirement

You need a **working JDK 17+** (JDK 21 recommended) for your Mac's processor architecture. Your screenshot showed `Bad CPU type in executable` with the old `/Library/Internet Plug-Ins/JavaAppletPlugin.plugin/.../bin/java`. That old plugin cannot run this project. The starter checks available JDKs and avoids selecting the browser plugin.

If no compatible JDK exists, this launcher prints a clear installation message instead of crashing. Install a macOS JDK from https://adoptium.net/temurin/releases/?version=21; pick **aarch64** for Apple Silicon or **x64** for Intel.

## Login (demo mode)

- Manager: `Tirth Patel` / `Tirth@1104`
- Staff: `Staff` / `Staff2026`

Demo mode works without MySQL, but inventory updates are temporary. To demonstrate a real MySQL database, follow README.md and configure MySQL Connector/J and the connection environment variables.

## What to show in class

`client/` holds HTML/CSS/JS. `server/src/hotel/Main.java` starts the Java HTTP server; `Router.java` maps webpage requests to services; `inventory/InventoryService.java` handles stock; `data/MySqlRepository.java` contains SQL. `database/schema.sql` defines tables. See DEMO_GUIDE.md for the full walkthrough.

After login, use the left sidebar to open each feature. Click Back to Dashboard on any feature page.
