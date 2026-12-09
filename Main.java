package hotel;

import com.sun.net.httpserver.HttpServer;
import hotel.data.DemoRepository;
import hotel.data.MySqlRepository;
import hotel.data.Repository;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) throws Exception {
        Path root = Paths.get("").toAbsolutePath().normalize();
        if (!Files.isDirectory(root.resolve("client"))) {
            throw new IllegalStateException(
                "Open the whole project folder in VS Code, not the server folder: " + root
            );
        }

        String mode = System.getenv().getOrDefault("HOTEL_DB_MODE", "demo").toLowerCase();
        Repository repository;
        if (mode.equals("mysql")) {
            repository = new MySqlRepository();
        } else if (mode.equals("demo")) {
            repository = new DemoRepository();
        } else {
            throw new IllegalArgumentException("HOTEL_DB_MODE must be demo or mysql");
        }

        int initialPort = Integer.parseInt(System.getenv().getOrDefault("HOTEL_PORT", "5000"));
        HttpServer server = null;
        int selectedPort = -1;

        for (int port = initialPort; port < initialPort + 5; port++) {
            try {
                server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
                selectedPort = port;
                break;
            } catch (java.net.BindException ex) {
                System.out.println("Port " + port + " is busy; trying another port.");
            }
        }

        if (server == null) {
            throw new IllegalStateException("No available port in the selected range.");
        }

        Router router = new Router(repository, root, mode);
        server.createContext("/", router::handle);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.println("--------------------------------------------------");
        System.out.println("HOTEL INVENTORY MANAGEMENT SYSTEM");
        System.out.println("Server: Java HTTP Server");
        System.out.println("Backend language: Java");
        System.out.println("Frontend: HTML / CSS / JavaScript");
        System.out.println("Database mode: " + mode.toUpperCase());
        System.out.println("OPEN IN SAFARI: http://localhost:" + selectedPort);
        System.out.println("Leave this VS Code process running.");
        System.out.println("--------------------------------------------------");
    }
}
