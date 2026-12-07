package menu.command;

import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Invoker-ul din Command: controllerele creeaza comenzile, iar executorul le ruleaza
 * (fiecare comanda intr-o tranzactie).
 */
@Component
public class CommandExecutor {

    private final TransactionTemplate transactionTemplate;

    public CommandExecutor(PlatformTransactionManager transactionManager) {
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public <T> T execute(Command<T> command) {
        return transactionTemplate.execute(status -> command.execute());
    }
}
