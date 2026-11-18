package hotel.inventory;

import hotel.data.Repository;
import java.util.ArrayList;
import java.util.List;

public class InventoryService {
    private final Repository repository;

    public InventoryService(Repository repository) {
        this.repository = repository;
    }

    public List<Repository.Item> view(String search, boolean onlyLow) throws Exception {
        List<Repository.Item> result = new ArrayList<>();
        String keyword = search.toLowerCase();

        for (Repository.Item item : repository.items()) {
            boolean isLow = item.quantity() <= item.minimumQty();
            boolean matches = (item.name() + " " + item.category())
                .toLowerCase().contains(keyword);

            if ((!onlyLow || isLow) && matches) {
                result.add(item);
            }
        }
        return result;
    }

    public List<Repository.Category> categories() throws Exception {
        return repository.categories();
    }

    public boolean update(int id, int quantity) throws Exception {
        if (id < 1 || quantity < 0) {
            return false;
        }
        return repository.updateQuantity(id, quantity);
    }

    public boolean add(String name, int category, int quantity, int minimum) throws Exception {
        if (!valid(name, category, quantity, minimum)) {
            return false;
        }
        return repository.addItem(name, category, quantity, minimum);
    }

    public boolean edit(int id, String name, int category, int quantity, int minimum)
        throws Exception {
        if (id < 1 || !valid(name, category, quantity, minimum)) {
            return false;
        }
        return repository.editItem(id, name, category, quantity, minimum);
    }

    private boolean valid(String name, int category, int quantity, int minimum) {
        return !name.isBlank()
            && name.length() <= 100
            && category > 0
            && quantity >= 0
            && minimum >= 0;
    }
}
