package hotel.data;
import hotel.util.Security;
import java.util.*;
public class DemoRepository implements Repository {
    private final Map<String, User> users = new LinkedHashMap<>();
    private final List<Category> categories = List.of(new Category(1, "Guest Supply"), new Category(2, "Bistro"), new Category(3, "Housekeeping"), new Category(4, "Office"));
    private final Map<Integer, Item> items = new LinkedHashMap<>();
    private int nextId = 1;
    public DemoRepository() {
        addUser("Tirth Patel", Security.hash("Tirth@1104"), "manager");
        addUser("Staff", Security.hash("Staff2026"), "staff");
        addItem("Bath Towels", 1, 82, 30);
        addItem("Coffee Cups", 2, 18, 25);
        addItem("Shampoo", 1, 41, 20);
        addItem("Printer Paper", 4, 9, 15);
        addItem("Cleaning Spray", 3, 28, 12);
    }
    public synchronized User findUser(String id) {
        return users.get(id);
    }
    public synchronized boolean addUser(String id, String hash, String role) {
        if (users.containsKey(id)) return false;
        users.put(id, new User(id,hash,role));
        return true;
    }
    public synchronized List<User> users() {
        return new ArrayList<>(users.values());
    }
    public synchronized List<Item> items() {
        return new ArrayList<>(items.values());
    }
    public List<Category> categories() {
        return categories;
    }
    private String category(int id) {
        return categories.stream().filter(c -> c.id()==id).map(Category::name).findFirst().orElse(null);
    }
    public synchronized boolean addItem(String name, int categoryId, int qty, int min) {
        String c=category(categoryId);
        if(c==null)return false;
        int id=nextId++;
        items.put(id,new Item(id,name,categoryId,c,qty,min));
        return true;
    }
    public synchronized boolean editItem(int id,String name,int categoryId,int qty,int min) {
        String c=category(categoryId);
        if(!items.containsKey(id)||c==null)return false;
        items.put(id,new Item(id,name,categoryId,c,qty,min));
        return true;
    }
    public synchronized boolean updateQuantity(int id,int qty) {
        Item item=items.get(id);
        if(item==null)return false;
        items.put(id,new Item(id,item.name(),item.categoryId(),item.category(),qty,item.minimumQty()));
        return true;
    }
}
