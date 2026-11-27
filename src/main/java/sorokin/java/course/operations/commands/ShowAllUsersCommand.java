package sorokin.java.course.operations.commands;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;
import sorokin.java.course.operations.ConsoleOperationType;
import sorokin.java.course.operations.OperationCommand;
import sorokin.java.course.user.UserService;

@Component
public class ShowAllUsersCommand implements OperationCommand {

    private final UserService userService;
    private final SessionFactory sessionFactory;

    public ShowAllUsersCommand(UserService userService, SessionFactory sessionFactory) {
        this.userService = userService;
        this.sessionFactory = sessionFactory;
    }

    @Override
    public void execute() {
        System.out.println("List of all users:");
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            userService.findAll(session).forEach(System.out::println);
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage() + ": Account wasn't created");
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.SHOW_ALL_USERS;
    }
}
