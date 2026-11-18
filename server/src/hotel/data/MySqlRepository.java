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
}
