package hotel.report;

import hotel.data.Repository;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportService {
    private final Repository repository;

    public ReportService(Repository repository) {
        this.repository = repository;
    }

    public Map<String, Object> summary() throws Exception {
        int items = 0;
        int totalUnits = 0;
        int lowStock = 0;
        Map<String, Integer> byCategory = new LinkedHashMap<>();

        for (Repository.Item item : repository.items()) {
            items++;
            totalUnits += item.quantity();
            if (item.quantity() <= item.minimumQty()) {
                lowStock++;
            }
            byCategory.merge(item.category(), 1, Integer::sum);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("items", items);
        report.put("totalUnits", totalUnits);
        report.put("lowStock", lowStock);
        report.put("categories", byCategory);
        return report;
    }
}
