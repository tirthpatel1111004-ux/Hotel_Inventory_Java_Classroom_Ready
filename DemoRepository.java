package hotel.data;
import hotel.util.Security;
import java.util.*;
public class DemoRepository implements Repository {
    private final Map<String, User> users = new LinkedHashMap<>();
    private final List<Category> categories = List.of(new Category(1, "Guest Supply"), new Category(2, "Bistro"), new Category(3, "Housekeeping"), new Category(4, "Office"));
    private final Map<Integer, Item> items = new LinkedHashMap<>();
    private final List<Activity> activity = new ArrayList<>();
    public synchronized void recordActivity(String employee, String action, String details) {
        activity.add(0, new Activity(java.time.Instant.now().toString(), employee, action, details));
    }
    public synchronized List<Activity> activities() {
        return new ArrayList<>(activity);
    }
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
    private final Map<Integer, Order> orders = new LinkedHashMap<>();
    private int nextOrder = 1;
    public synchronized List<Order> orders() {
        return new ArrayList<>(orders.values());
    }
    public synchronized boolean createOrder(int itemId, int quantity, String supplier, String employee) {
        Item item = items.get(itemId);
        if (item == null || quantity <= 0 || (item.quantity() > 0 && item.quantity() >= item.minimumQty())) return false;
        if (orders.values().stream().anyMatch(o -> o.itemId() == itemId && o.status().equals("OPEN"))) return false;
        int id = nextOrder++;
        orders.put(id, new Order(id, itemId, item.name(), quantity, supplier, "OPEN", employee, java.time.Instant.now().toString()));
        return true;
    }
    public synchronized boolean closeOrder(int id, boolean receive) {
        Order o = orders.get(id);
        if (o == null || !o.status().equals("OPEN")) return false;
        Item item = items.get(o.itemId());
        if (receive && (item == null || (long)item.quantity() + o.quantity() > Integer.MAX_VALUE)) return false;
        if (receive) updateQuantity(item.id(), item.quantity() + o.quantity());
        orders.put(id, new Order(o.id(), o.itemId(), o.itemName(), o.quantity(), o.supplier(), receive ? "RECEIVED" : "CANCELLED", o.createdBy(), o.createdAt()));
        return true;
    }
}
