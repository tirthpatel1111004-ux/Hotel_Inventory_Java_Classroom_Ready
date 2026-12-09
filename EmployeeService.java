package hotel.user;

import hotel.data.Repository;
import hotel.util.Security;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EmployeeService {
    private final Repository repository;

    public EmployeeService(Repository repository) {
        this.repository = repository;
    }

    public boolean create(String id, String password, String role) throws Exception {
        if (id.isBlank() || id.length() > 80 || password.length() < 8) {
            return false;
        }
        if (!role.equals("staff") && !role.equals("manager")) {
            return false;
        }
        return repository.addUser(id, Security.hash(password), role);
    }

    public List<Map<String, String>> list() throws Exception {
        List<Map<String, String>> result = new ArrayList<>();
        for (Repository.User user : repository.users()) {
            result.add(Map.of(
                "employeeId", user.employeeId(),
                "role", user.role()
            ));
        }
        return result;
    }
}
