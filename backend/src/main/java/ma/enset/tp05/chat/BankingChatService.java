package ma.enset.tp05.chat;

import lombok.RequiredArgsConstructor;
import ma.enset.tp05.services.DashboardService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BankingChatService {

    private final RagService ragService;
    private final DashboardService dashboardService;

    public String chat(String message) {
        String lower = message.toLowerCase();
        if (lower.contains("statistique") || lower.contains("dashboard") || lower.contains("nombre de clients")) {
            var stats = dashboardService.getStats();
            return """
                    Statistiques bancaires actuelles:
                    - Clients: %d
                    - Comptes: %d
                    - Operations: %d
                    - Solde total: %.2f MAD
                    - Debits: %d | Credits: %d
                    """.formatted(
                    stats.getTotalCustomers(),
                    stats.getTotalAccounts(),
                    stats.getTotalOperations(),
                    stats.getTotalBalance(),
                    stats.getDebitCount(),
                    stats.getCreditCount()
            );
        }
        return ragService.ask(message);
    }
}
