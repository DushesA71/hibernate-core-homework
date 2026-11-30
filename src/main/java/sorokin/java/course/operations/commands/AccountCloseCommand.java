package sorokin.java.course.operations.commands;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;
import sorokin.java.course.account.AccountService;
import sorokin.java.course.console.ConsoleInput;
import sorokin.java.course.operations.ConsoleOperationType;
import sorokin.java.course.operations.OperationCommand;
import sorokin.java.course.user.User;
import sorokin.java.course.user.UserService;

import java.util.ArrayList;

@Component
public class AccountCloseCommand implements OperationCommand {

    private final AccountService accountService;
    private final UserService userService;
    private final ConsoleInput consoleInput;
    private final SessionFactory sessionFactory;

    public AccountCloseCommand(AccountService accountService, UserService userService, ConsoleInput consoleInput, SessionFactory sessionFactory) {
        this.accountService = accountService;
        this.userService = userService;
        this.consoleInput = consoleInput;
        this.sessionFactory = sessionFactory;
    }

    @Override
    public void execute() {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            try{
                int accountId = consoleInput.readPositiveInt("Enter account id to close:", "account id");
                var closedAccount = accountService.closeAccount(accountId, session);
                var user = userService.findUserById(closedAccount.getUserId(), session);
                user.getAccountList().remove(closedAccount);
                System.out.println("Account " + accountId + " closed.");
                tx.commit();
                }
            catch (Exception e){
                tx.rollback();
                throw e;
            }
        } catch (Exception e){
            throw new IllegalArgumentException(e.getMessage() + ": User wasn't created");
        }

    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_CLOSE;
    }
}
