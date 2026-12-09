package hotel;

import com.sun.net.httpserver.HttpExchange;
import hotel.auth.AuthService;
import hotel.data.Repository;
import hotel.inventory.InventoryService;
import hotel.report.ReportService;
import hotel.user.EmployeeService;
import hotel.util.Web;
import java.nio.file.*;
import java.util.*;

public class Router {
    private final Repository repository;
    private final AuthService auth;
    private final InventoryService inventory;
    private final ReportService reports;
    private final EmployeeService employees;
    private final Path client;
    private final String mode;
    public Router(Repository repository,Path projectRoot,String mode) {
        this.repository=repository;
        auth=new AuthService(repository);
        inventory=new InventoryService(repository);
        reports=new ReportService(repository);
        employees=new EmployeeService(repository);
        client=projectRoot.resolve("client").toAbsolutePath().normalize();
        this.mode=mode;
    }
    private String cookie(HttpExchange x) {
        String line=x.getRequestHeaders().getFirst("Cookie");
        if(line==null) {
            return "";
        }
        for(String s:line.split(";")) {
            s=s.trim();
            if(s.startsWith("hotel_session=")) {
                return s.substring(14);
            }
        }
        return "";
    }
    public void handle(HttpExchange x) {
        try {
            String path=x.getRequestURI().getPath();
            if(path.startsWith("/api/")) {
                api(x,path);
                return;
            }
            if(!x.getRequestMethod().equals("GET")) {
                Web.error(x,405,"GET required");
                return;
            }
            if(path.equals("/")) {
                Web.redirect(x, auth.getUser(cookie(x)) == null ? "/login" : "/dashboard");
                return;
            }
            if(path.equals("/orders"))path="/orders.html";
            if(path.equals("/dashboard"))path="/dashboard.html";
            if(path.equals("/search"))path="/search.html";
            if(path.equals("/quantity"))path="/quantity.html";
            if(path.equals("/activity"))path="/activity.html";
            if(path.equals("/login"))path="/login.html";
            if(path.equals("/inventory"))path="/inventory.html";
            if(path.equals("/low-stock"))path="/low-stock.html";
            if(path.equals("/manage-items"))path="/manage-items.html";
            if(path.equals("/reports"))path="/reports.html";
            if(path.equals("/employees"))path="/employees.html";

            // Protect manager pages on the server, not only through browser JavaScript.
            boolean managerPage = path.equals("/manage-items.html")
                || path.equals("/reports.html")
                || path.equals("/employees.html") || path.equals("/activity.html") || path.equals("/orders.html");
            if (path.endsWith(".html") && !path.equals("/login.html")) {
                Repository.User visitor = auth.getUser(cookie(x));
                if (visitor == null) {
                    Web.redirect(x, "/login");
                    return;
                }
                if (managerPage && !visitor.role().equals("manager")) {
                    Web.error(x, 403, "Manager access required");
                    return;
                }
            }
            Path file=client.resolve(path.substring(1)).normalize();
            if(!file.startsWith(client)||!Files.isRegularFile(file)) {
                Web.error(x,404,"Page not found");
                return;
            }
            String type=path.endsWith(".html")?"text/html":path.endsWith(".js")?"text/javascript":path.endsWith(".css")?"text/css":"application/octet-stream";
            Web.send(x,200,type+"; charset=utf-8",Files.readAllBytes(file));
        }
        catch(IllegalArgumentException ex) {
            safeError(x,400,"Invalid input");
        }
        catch(Exception ex) {
            ex.printStackTrace();
            safeError(x,500,"Server error. Check VS Code output.");
        }
    }
    private void safeError(HttpExchange x,int code,String message) {
        try {
            Web.error(x,code,message);
        }
        catch(Exception ignored) {
        }
    }
    private void api(HttpExchange x,String path)throws Exception {
        Map<String,String> p=Web.params(x);
        if(path.equals("/api/status")) {
            Web.json(x,200,Map.of("server","Java HTTP Server","databaseMode",mode));
            return;
        }
        if(path.equals("/api/login")) {
            if(!x.getRequestMethod().equals("POST")) {
                Web.error(x,405,"POST required");
                return;
            }
            String token=auth.login(Web.str(p,"employeeId"),p.getOrDefault("password",""));
            if(token==null) {
                Web.error(x,401,"Invalid employee ID or password");
                return;
            }
            x.getResponseHeaders().add("Set-Cookie","hotel_session="+token+"; Path=/; HttpOnly; SameSite=Lax");
            Web.json(x,200,Map.of("ok",true));
            return;
        }
        if(path.equals("/api/logout")) {
            if(!x.getRequestMethod().equals("POST")) {
                Web.error(x,405,"POST required");
                return;
            }
            auth.logout(cookie(x));
            x.getResponseHeaders().add("Set-Cookie","hotel_session=; Path=/; HttpOnly; Max-Age=0; SameSite=Lax");
            Web.json(x,200,Map.of("ok",true));
            return;
        }
        Repository.User user=auth.getUser(cookie(x));
        if(user==null) {
            Web.error(x,401,"Please sign in");
            return;
        }
        boolean manager=user.role().equals("manager");
        if(path.equals("/api/me")) {
            Web.json(x,200,Map.of("employeeId",user.employeeId(),"role",user.role(),"mode",mode));
            return;
        }
        // Read-only endpoints must use GET.
        if (path.equals("/api/inventory") || path.equals("/api/low-stock")
            || path.equals("/api/categories") || path.equals("/api/reports")
            || path.equals("/api/employees") || path.equals("/api/me")) {
            if (!x.getRequestMethod().equals("GET")) {
                Web.error(x, 405, "GET required");
                return;
            }
        }
        if(path.equals("/api/inventory")) {
            Web.json(x,200,inventory.view(Web.str(p,"search"),false));
            return;
        }
        if(path.equals("/api/low-stock")) {
            Web.json(x,200,inventory.view("",true));
            return;
        }
        if(path.equals("/api/categories")) {
            Web.json(x,200,inventory.categories());
            return;
        }
        if(path.equals("/api/quantity")) {
            if(!post(x))return;
            int id = Web.number(p,"id"), quantity = Web.number(p,"quantity");
            boolean ok=inventory.update(id,quantity);
            if (ok) repository.recordActivity(user.employeeId(), "Quantity updated", "Item #" + id + " set to " + quantity);
            Web.json(x,ok?200:400,Map.of("ok",ok));
            return;
        }
        if(!manager) {
            Web.error(x,403,"Manager access required");
            return;
        }
        if (path.equals("/api/orders")) {
            if (!x.getRequestMethod().equals("GET")) { Web.error(x,405,"GET required"); return; }
            Web.json(x,200,repository.orders());
            return;
        }
        if (path.equals("/api/orders/create")) {
            if (!post(x)) return;
            int id=Web.number(p,"itemId"), qty=Web.number(p,"quantity");
            String supplier=Web.str(p,"supplier");
            if (qty<=0 || supplier.isBlank() || supplier.length()>120 || supplier.chars().anyMatch(Character::isISOControl)) { Web.error(x,400,"Enter a positive quantity and supplier name"); return; }
            if (!repository.createOrder(id,qty,supplier,user.employeeId())) { Web.error(x,409,"Item is not below minimum or already has an open order"); return; }
            repository.recordActivity(user.employeeId(),"Order created","Item #"+id+" | quantity "+qty);
            Web.json(x,200,Map.of("ok",true)); return;
        }
        if (path.equals("/api/orders/receive") || path.equals("/api/orders/cancel")) {
            if (!post(x)) return;
            int id=Web.number(p,"id"); boolean receive=path.endsWith("/receive");
            if (!repository.closeOrder(id,receive)) { Web.error(x,409,"Order is not open or stock limit exceeded"); return; }
            repository.recordActivity(user.employeeId(),receive?"Order received":"Order cancelled","Order #"+id);
            Web.json(x,200,Map.of("ok",true)); return;
        }
        if(path.equals("/api/items/add")||path.equals("/api/items/edit")) {
            if(!post(x))return;
            String name=Web.str(p,"name");
            int cat=Web.number(p,"categoryId"),qty=Web.number(p,"quantity"),min=Web.number(p,"minimumQty");
            boolean adding = path.endsWith("/add");
            boolean ok=adding?inventory.add(name,cat,qty,min):inventory.edit(Web.number(p,"id"),name,cat,qty,min);
            if (ok) repository.recordActivity(user.employeeId(), adding ? "Item added" : "Item edited", name + " | quantity " + qty);
            Web.json(x,ok?200:400,Map.of("ok",ok));
            return;
        }
        if (path.equals("/api/activity") || path.equals("/api/activity.csv") || path.equals("/api/inventory.csv")) {
            if (!x.getRequestMethod().equals("GET")) {
                Web.error(x,405,"GET required");
                return;
            }
            if (path.equals("/api/activity")) {
                Web.json(x,200,repository.activities());
            } else if (path.equals("/api/activity.csv")) {
                StringBuilder csv = new StringBuilder("Time (UTC),Employee,Action,Details\r\n");
                for (Repository.Activity a : repository.activities()) csv.append(csvRow(a.time(),a.employee(),a.action(),a.details()));
                sendCsv(x,"activity.csv",csv.toString());
            } else {
                StringBuilder csv = new StringBuilder("ID,Item,Category,Quantity,Minimum,Status\r\n");
                for (Repository.Item i : repository.items()) csv.append(csvRow(i.id(),i.name(),i.category(),i.quantity(),i.minimumQty(),(i.quantity()==0 || i.quantity()<i.minimumQty())?"LOW":"OK"));
                sendCsv(x,"inventory.csv",csv.toString());
            }
            return;
        }
        if(path.equals("/api/reports")) {
            Web.json(x,200,reports.summary());
            return;
        }
        if(path.equals("/api/employees")) {
            Web.json(x,200,employees.list());
            return;
        }
        if(path.equals("/api/employees/add")) {
            if(!post(x))return;
            boolean ok=employees.create(Web.str(p,"employeeId"),p.getOrDefault("password",""),Web.str(p,"role"));
            if (ok) repository.recordActivity(user.employeeId(), "Employee created", Web.str(p,"employeeId") + " (" + Web.str(p,"role") + ")");
            Web.json(x,ok?200:400,Map.of("ok",ok));
            return;
        }
        Web.error(x,404,"Unknown API route");
    }
    private String csvRow(Object... values) {
        List<String> cells = new ArrayList<>();
        for (Object value : values) {
            String v = String.valueOf(value);
            if (value instanceof String && v.stripLeading().matches("(?s)^[=+@-].*")) v = "'" + v;
            cells.add("\"" + v.replace("\"", "\"\"") + "\"");
        }
        return String.join(",",cells) + "\r\n";
    }
    private void sendCsv(HttpExchange x,String filename,String csv) throws Exception {
        x.getResponseHeaders().set("Content-Disposition","attachment; filename=" + filename);
        Web.send(x,200,"text/csv; charset=utf-8",csv.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    private boolean post(HttpExchange x)throws Exception {
        if(x.getRequestMethod().equals("POST")) {
            return true;
        }
        Web.error(x,405,"POST required");
        return false;
    }
}
