package ma.enset.tp05.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class DashboardStatsDTO {
    private long totalCustomers;
    private long totalAccounts;
    private long totalOperations;
    private double totalBalance;
    private long debitCount;
    private long creditCount;
    private List<Map<String, Object>> accountsByType;
    private List<Map<String, Object>> operationsByMonth;
}
