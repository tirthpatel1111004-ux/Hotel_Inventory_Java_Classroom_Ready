# Integration review

Java 21 compilation and local demo HTTP integration: PASS.
JavaScript syntax checks: PASS.

Verified: nine authenticated pages, dashboard return links, staff and manager login, protected manager routes, inventory search, quantity changes and negative quantity rejection, low-stock list, item add/edit, employee creation, report totals, activity history, both CSV downloads and logout.

To repeat the checks, start a fresh DEMO server and run `python3 tests/demo_integration.py http://localhost:5000` (replace port if needed). Tests create temporary demo records; restart the server to reset. Do not run the test against MySQL. Python is only used for optional testing, not the application server.

Not verified: actual MySQL connection/persistence, Mac-specific JDK setup, or visual behavior in Safari. MySQL integration and final QA remain upcoming project milestones.
