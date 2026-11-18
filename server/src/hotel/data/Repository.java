package hotel.data;
import java.util.*;
public interface Repository {
    record User(String employeeId, String passwordHash, String role) {
    }
    record Item(int id, String name, int categoryId, String category, int quantity, int minimumQty) {
    }
    record Category(int id, String name) {
    }
    User findUser(String employeeId) throws Exception;
    boolean addUser(String employeeId, String passwordHash, String role) throws Exception;
    List<User> users() throws Exception;
    List<Item> items() throws Exception;
    List<Category> categories() throws Exception;
    boolean addItem(String name, int categoryId, int quantity, int minimumQty) throws Exception;
    boolean editItem(int id, String name, int categoryId, int quantity, int minimumQty) throws Exception;
    boolean updateQuantity(int id, int quantity) throws Exception;
}
