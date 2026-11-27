package sorokin.java.course.operations.commands;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Component;
import sorokin.java.course.console.ConsoleInput;
import sorokin.java.course.operations.ConsoleOperationType;
import sorokin.java.course.operations.OperationCommand;
import sorokin.java.course.user.UserService;

@Component
public class CreateUserCommand implements OperationCommand {

    private final UserService userService;
    private final ConsoleInput consoleInput;
    private final SessionFactory sessionFactory;

    public CreateUserCommand(UserService userService, ConsoleInput consoleInput, SessionFactory sessionFactory) {
        this.userService = userService;
        this.consoleInput = consoleInput;
        this.sessionFactory = sessionFactory;
    }

    @Override
    public void execute() {
        String login = consoleInput.readRequiredString("Enter login:", "login");
        var user = userService.createUser(login, sessionFactory);
        System.out.println("User created: " + user);
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.USER_CREATE;
    }
}
