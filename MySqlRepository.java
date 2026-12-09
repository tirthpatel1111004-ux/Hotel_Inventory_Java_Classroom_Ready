package hotel.data;
import hotel.util.Security;
import java.sql.*;
import java.util.*;
public class MySqlRepository implements Repository {
    private final String url, user, password;
    public MySqlRepository() throws Exception {
        url = System.getenv().getOrDefault("HOTEL_DB_URL", "jdbc:mysql://localhost:3306/hotel_inventory");
        user = System.getenv().getOrDefault("HOTEL_DB_USER", "root");
        password = System.getenv().getOrDefault("HOTEL_DB_PASSWORD", "");
        Class.forName("com.mysql.cj.jdbc.Driver");
        try (Connection c=connect()) {
            try (Statement s=c.createStatement()) {
                s.execute("SELECT 1 FROM users LIMIT 1");
            }
        }
        boolean seedDemoUsers = System.getenv()
            .getOrDefault("HOTEL_SEED_DEMO_USERS", "false")
            .equalsIgnoreCase("true");
        if (seedDemoUsers && users().isEmpty()) {
            addUser("Tirth Patel",Security.hash("Tirth@1104"),"manager");
            addUser("Staff",Security.hash("Staff2026"),"staff");
        }
    }
    public void recordActivity(String employee, String action, String details) throws Exception {
        String sql = "INSERT INTO activity (event_time, employee_id, action, details) VALUES (UTC_TIMESTAMP(),?,?,?)";
        try (Connection c = connect(); PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, employee);
            stmt.setString(2, action);
            stmt.setString(3, details);
            stmt.executeUpdate();
        }
    }
    public List<Activity> activities() throws Exception {
        List<Activity> list = new ArrayList<>();
        try (Connection c = connect(); Statement stmt = c.createStatement();
             ResultSet r = stmt.executeQuery("SELECT event_time,employee_id,action,details FROM activity ORDER BY activity_id DESC")) {
            while (r.next()) list.add(new Activity(r.getString(1),r.getString(2),r.getString(3),r.getString(4)));
        }
        return list;
    }
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url,user,password);
    }
    public User findUser(String id) throws Exception {
        try(Connection c=connect(); PreparedStatement s=c.prepareStatement("SELECT employee_id,password_hash,role FROM users WHERE employee_id=?")) {
            s.setString(1,id);
            try(ResultSet r=s.executeQuery()) {
                return r.next()?new User(r.getString(1),r.getString(2),r.getString(3)):null;
            }
        }
    }
    public boolean addUser(String id,String hash,String role) throws Exception {
        try(Connection c=connect();PreparedStatement s=c.prepareStatement("INSERT INTO users(employee_id,password_hash,role) VALUES(?,?,?)")) {
            s.setString(1,id);
            s.setString(2,hash);
            s.setString(3,role);
            try {
                return s.executeUpdate()==1;
            }
            catch(SQLIntegrityConstraintViolationException e) {
                return false;
            }
        }
    }
    public List<User> users() throws Exception {
        List<User> list=new ArrayList<>();
        try(Connection c=connect();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT employee_id,password_hash,role FROM users ORDER BY employee_id")) {
            while(r.next())list.add(new User(r.getString(1),r.getString(2),r.getString(3)));
        }
        return list;
    }
    public List<Category> categories() throws Exception {
        List<Category> list=new ArrayList<>();
        try(Connection c=connect();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT category_id,name FROM categories ORDER BY category_id")) {
            while(r.next())list.add(new Category(r.getInt(1),r.getString(2)));
        }
        return list;
    }
    public List<Item> items() throws Exception {
        List<Item> list=new ArrayList<>();
        String sql="SELECT i.item_id,i.name,i.category_id,c.name,i.quantity,i.minimum_qty FROM inventory i JOIN categories c ON c.category_id=i.category_id ORDER BY i.item_id";
        try(Connection c=connect();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)) {
            while(r.next())list.add(new Item(r.getInt(1),r.getString(2),r.getInt(3),r.getString(4),r.getInt(5),r.getInt(6)));
        }
        return list;
    }
    public boolean addItem(String name,int categoryId,int qty,int min) throws Exception {
        try(Connection c=connect();PreparedStatement s=c.prepareStatement("INSERT INTO inventory(name,category_id,quantity,minimum_qty) VALUES(?,?,?,?)")) {
            s.setString(1,name);
            s.setInt(2,categoryId);
            s.setInt(3,qty);
            s.setInt(4,min);
            return s.executeUpdate()==1;
        }
    }
    public boolean editItem(int id,String name,int categoryId,int qty,int min) throws Exception {
        try(Connection c=connect();PreparedStatement s=c.prepareStatement("UPDATE inventory SET name=?,category_id=?,quantity=?,minimum_qty=? WHERE item_id=?")) {
            s.setString(1,name);
            s.setInt(2,categoryId);
            s.setInt(3,qty);
            s.setInt(4,min);
            s.setInt(5,id);
            return s.executeUpdate()==1;
        }
    }
    public boolean updateQuantity(int id,int qty) throws Exception {
        try(Connection c=connect();PreparedStatement s=c.prepareStatement("UPDATE inventory SET quantity=? WHERE item_id=?")) {
            s.setInt(1,qty);
            s.setInt(2,id);
            return s.executeUpdate()==1;
        }
    }
    public List<Order> orders() throws Exception {
        List<Order> list = new ArrayList<>();
        try (Connection c = connect(); Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT order_id,item_id,item_name,quantity,supplier,status,created_by,created_at FROM stock_orders ORDER BY order_id DESC")) {
            while (r.next()) list.add(new Order(r.getInt(1),r.getInt(2),r.getString(3),r.getInt(4),r.getString(5),r.getString(6),r.getString(7),r.getString(8)));
        }
        return list;
    }
    public synchronized boolean createOrder(int itemId, int quantity, String supplier, String employee) throws Exception {
        if (quantity <= 0) return false;
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try {
                String name;
                try (PreparedStatement s = c.prepareStatement("SELECT name,quantity,minimum_qty FROM inventory WHERE item_id=? FOR UPDATE")) {
                    s.setInt(1,itemId);
                    try (ResultSet r = s.executeQuery()) {
                        if (!r.next() || (r.getInt(2)>0 && r.getInt(2)>=r.getInt(3))) { c.rollback(); return false; }
                        name = r.getString(1);
                    }
                }
                try (PreparedStatement s = c.prepareStatement("SELECT order_id FROM stock_orders WHERE item_id=? AND status='OPEN'")) {
                    s.setInt(1,itemId);
                    try (ResultSet r = s.executeQuery()) { if (r.next()) { c.rollback(); return false; } }
                }
                try (PreparedStatement s = c.prepareStatement("INSERT INTO stock_orders(item_id,item_name,quantity,supplier,status,created_by,created_at) VALUES(?,?,?,?,'OPEN',?,UTC_TIMESTAMP())")) {
                    s.setInt(1,itemId); s.setString(2,name); s.setInt(3,quantity); s.setString(4,supplier); s.setString(5,employee); s.executeUpdate();
                }
                c.commit(); return true;
            } catch (Exception e) { c.rollback(); throw e; }
        }
    }
    public synchronized boolean closeOrder(int id, boolean receive) throws Exception {
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try {
                int itemId, quantity;
                try (PreparedStatement s = c.prepareStatement("SELECT item_id,quantity FROM stock_orders WHERE order_id=? AND status='OPEN' FOR UPDATE")) {
                    s.setInt(1,id);
                    try (ResultSet r=s.executeQuery()) {
                        if (!r.next()) { c.rollback(); return false; }
                        itemId=r.getInt(1); quantity=r.getInt(2);
                    }
                }
                if (receive) try (PreparedStatement s = c.prepareStatement("UPDATE inventory SET quantity=quantity+? WHERE item_id=? AND quantity<=?")) {
                    s.setInt(1,quantity); s.setInt(2,itemId); s.setInt(3,Integer.MAX_VALUE-quantity);
                    if(s.executeUpdate()!=1) { c.rollback(); return false; }
                }
                try (PreparedStatement s=c.prepareStatement("UPDATE stock_orders SET status=? WHERE order_id=?")) {
                    s.setString(1,receive?"RECEIVED":"CANCELLED"); s.setInt(2,id); s.executeUpdate();
                }
                c.commit(); return true;
            } catch(Exception e) { c.rollback(); throw e; }
        }
    }
}
