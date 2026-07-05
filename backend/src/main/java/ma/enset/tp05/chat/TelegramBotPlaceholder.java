package ma.enset.tp05.chat;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Point d'extension Telegram : ajouter la dependance telegrambots au pom.xml
 * et implementer l'enregistrement du bot ici (voir README).
 */
@Component
@ConditionalOnProperty(name = "tp05.telegram.enabled", havingValue = "true")
@Slf4j
public class TelegramBotPlaceholder {

    @Value("${tp05.telegram.bot-username:}")
    private String botUsername;

    public TelegramBotPlaceholder() {
        log.warn("""
                Telegram active mais le module bot n'est pas compile.
                Ajoutez org.telegram:telegrambots:6.9.7.1 au pom.xml
                et implementez BankingTelegramBot selon le README.
                Bot attendu: {}
                """, botUsername);
    }
}
