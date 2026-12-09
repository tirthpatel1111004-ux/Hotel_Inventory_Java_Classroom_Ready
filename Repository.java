package hotel.data;
import java.util.*;
public interface Repository {
    record User(String employeeId, String passwordHash, String role) {
    }
    record Item(int id, String name, int categoryId, String category, int quantity, int minimumQty) {
    }
    record Category(int id, String name) {
    }
    record Order(int id, int itemId, String itemName, int quantity, String supplier, String status, String createdBy, String createdAt) {}
    List<Order> orders() throws Exception;
    boolean createOrder(int itemId, int quantity, String supplier, String employee) throws Exception;
    boolean closeOrder(int id, boolean receive) throws Exception;
    record Activity(String time, String employee, String action, String details) {}
    void recordActivity(String employee, String action, String details) throws Exception;
    List<Activity> activities() throws Exception;
    User findUser(String employeeId) throws Exception;
    boolean addUser(String employeeId, String passwordHash, String role) throws Exception;
    List<User> users() throws Exception;
    List<Item> items() throws Exception;
    List<Category> categories() throws Exception;
    boolean addItem(String name, int categoryId, int quantity, int minimumQty) throws Exception;
    boolean editItem(int id, String name, int categoryId, int quantity, int minimumQty) throws Exception;
    boolean updateQuantity(int id, int quantity) throws Exception;
}
