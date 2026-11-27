package sorokin.java.course.operations.commands;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;
import sorokin.java.course.account.Account;
import sorokin.java.course.account.AccountService;
import sorokin.java.course.console.ConsoleInput;
import sorokin.java.course.operations.ConsoleOperationType;
import sorokin.java.course.operations.OperationCommand;
import sorokin.java.course.user.UserService;

@Component
public class AccountCreateCommand implements OperationCommand {

    private final AccountService accountService;
    private final UserService userService;
    private final ConsoleInput consoleInput;
    private final SessionFactory sessionFactory;

    public AccountCreateCommand(AccountService accountService, UserService userService, ConsoleInput consoleInput, SessionFactory sessionFactory) {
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
                int userId = consoleInput.readPositiveInt("Enter user id:", "user id");
                var user = userService.findUserById(userId, session);
                Account account = accountService.createAccount(user);
                user.getAccountList().add(account);
                System.out.println("Account created: " + account);
                tx.commit();
            } catch (Exception e){
                tx.rollback();
                throw e;
            }
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage() + ": Account wasn't created");
        }

    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_CREATE;
    }
}
