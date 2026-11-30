package sorokin.java.course.config;

import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import sorokin.java.course.account.Account;
import sorokin.java.course.user.User;

import java.util.Scanner;

@Configuration
@PropertySource("classpath:application.properties")
@ComponentScan("sorokin.java.course")
public class ApplicationConfiguration {

    @Bean
    public SessionFactory sessionFactory() {
        org.hibernate.cfg.Configuration configuration =
                new org.hibernate.cfg.Configuration();
        configuration.addAnnotatedClass(User.class);
        configuration.addAnnotatedClass(Account.class);
        // Настройки подключения
        configuration.setProperty("jakarta.persistence.jdbc.driver", "org.postgresql.Driver");
        configuration.setProperty("jakarta.persistence.jdbc.url", "jdbc:postgresql://localhost:5432/testdb");
        configuration.setProperty("jakarta.persistence.jdbc.user", "postgres");
        configuration.setProperty("jakarta.persistence.jdbc.password", "root");
        // Чтобы видеть SQL из Hibernate
        configuration.setProperty("hibernate.show_sql", "true");
        // Стратегия управления схемой: для обучения используем create-drop
        //configuration.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        return configuration.buildSessionFactory();
    }
    @Bean
    public Scanner scanner() {
        return new Scanner(System.in);
    }

}
