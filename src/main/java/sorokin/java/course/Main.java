package sorokin.java.course;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import sorokin.java.course.config.ApplicationConfiguration;
import sorokin.java.course.console.OperationsConsoleListener;

public class Main {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(ApplicationConfiguration.class);
        OperationsConsoleListener operationConsoleListener = context.getBean(OperationsConsoleListener.class);
        operationConsoleListener.runBank();
        context.close();
    }
}
