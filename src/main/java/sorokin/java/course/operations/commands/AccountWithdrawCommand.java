package sorokin.java.course.operations.commands;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;
import sorokin.java.course.account.AccountService;
import sorokin.java.course.console.ConsoleInput;
import sorokin.java.course.operations.ConsoleOperationType;
import sorokin.java.course.operations.OperationCommand;

@Component
public class AccountWithdrawCommand implements OperationCommand {

    private final AccountService accountService;
    private final ConsoleInput consoleInput;
    private final SessionFactory sessionFactory;

    public AccountWithdrawCommand(AccountService accountService, ConsoleInput consoleInput, SessionFactory sessionFactory) {
        this.accountService = accountService;
        this.consoleInput = consoleInput;
        this.sessionFactory = sessionFactory;
    }

    @Override
    public void execute() {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                int accountId = consoleInput.readPositiveInt("Enter account id:", "account id");
                int amount = consoleInput.readPositiveInt("Enter amount:", "amount");

                accountService.withdraw(accountId, amount, session);
                tx.commit();
                System.out.println("Withdrawn " + amount + " from account " + accountId + ".");
            } catch (Exception e) {
                tx.rollback();
                throw e;
            }
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage() + ": Withdraw is declined");
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_WITHDRAW;
    }
}
