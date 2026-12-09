package hotel.auth;

import hotel.data.Repository;
import hotel.util.Security;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AuthService {
    private final Repository repository;
    private final Map<String, String> sessions = new ConcurrentHashMap<>();

    public AuthService(Repository repository) {
        this.repository = repository;
    }

    public String login(String employeeId, String password) throws Exception {
        Repository.User user = repository.findUser(employeeId);
        if (user == null || !Security.verify(password, user.passwordHash())) {
            return null;
        }
        String token = UUID.randomUUID().toString();
        sessions.put(token, employeeId);
        return token;
    }

    public Repository.User getUser(String token) throws Exception {
        String employeeId = sessions.get(token);
        if (employeeId == null) {
            return null;
        }
        return repository.findUser(employeeId);
    }

    public void logout(String token) {
        sessions.remove(token);
    }
}
