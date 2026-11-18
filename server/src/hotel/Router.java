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
    private final AuthService auth;
    private final InventoryService inventory;
    private final ReportService reports;
    private final EmployeeService employees;
    private final Path client;
    private final String mode;
    public Router(Repository repository,Path projectRoot,String mode) {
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
            if(path.equals("/"))path="/login.html";
            if(path.equals("/login"))path="/login.html";
            if(path.equals("/inventory"))path="/inventory.html";
            if(path.equals("/low-stock"))path="/low-stock.html";
            if(path.equals("/manage-items"))path="/manage-items.html";
            if(path.equals("/reports"))path="/reports.html";
            if(path.equals("/employees"))path="/employees.html";

            // Protect manager pages on the server, not only through browser JavaScript.
            boolean managerPage = path.equals("/manage-items.html")
                || path.equals("/reports.html")
                || path.equals("/employees.html");
            if (managerPage) {
                Repository.User visitor = auth.getUser(cookie(x));
                if (visitor == null) {
                    Web.redirect(x, "/login");
                    return;
                }
                if (!visitor.role().equals("manager")) {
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
            boolean ok=inventory.update(Web.number(p,"id"),Web.number(p,"quantity"));
            Web.json(x,ok?200:400,Map.of("ok",ok));
            return;
        }
        if(!manager) {
            Web.error(x,403,"Manager access required");
            return;
        }
        if(path.equals("/api/items/add")||path.equals("/api/items/edit")) {
            if(!post(x))return;
            String name=Web.str(p,"name");
            int cat=Web.number(p,"categoryId"),qty=Web.number(p,"quantity"),min=Web.number(p,"minimumQty");
            boolean ok=path.endsWith("/add")?inventory.add(name,cat,qty,min):inventory.edit(Web.number(p,"id"),name,cat,qty,min);
            Web.json(x,ok?200:400,Map.of("ok",ok));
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
            Web.json(x,ok?200:400,Map.of("ok",ok));
            return;
        }
        Web.error(x,404,"Unknown API route");
    }
    private boolean post(HttpExchange x)throws Exception {
        if(x.getRequestMethod().equals("POST")) {
            return true;
        }
        Web.error(x,405,"POST required");
        return false;
    }
}
