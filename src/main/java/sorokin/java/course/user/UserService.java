package sorokin.java.course.user;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;
import sorokin.java.course.account.AccountService;
import sorokin.java.course.user.User;

import java.util.*;

@Component
public class UserService {

    private final Map<Integer, User> userMap;
    private final Set<String> takenLogins;
    private final AccountService accountService;

    public UserService(AccountService accountService) {
        this.userMap = new HashMap<>();
        this.takenLogins = new HashSet<>();
        this.accountService = accountService;
    }

    public User createUser(String login, SessionFactory sessionFactory) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            try{
                String normalizedLogin = validateLogin(login);
                if (takenLogins.contains(normalizedLogin)) {
                    throw new IllegalArgumentException("User already exists with login=%s".formatted(normalizedLogin));
                }

                var user = new User(normalizedLogin);
//                var defaultAccount = accountService.createAccount(user);
//                user.getAccountList().add(defaultAccount);

//                userMap.put(idCounter, user);
                takenLogins.add(normalizedLogin);
                session.persist(user);
                user.setAccountList(List.of(accountService.createAccount(user)));
                tx.commit();
                return user;}
            catch (Exception e){
                tx.rollback();
                throw e;
            }
        } catch (Exception e){
            throw new IllegalArgumentException(e.getMessage() + ": User wasn't created");
        }
    }

    public User findUserById(Integer id, Session session) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("user id must be > 0");
        }
        var user = session.createQuery("SELECT DISTINCT u FROM User u WHERE u.id = :id", User.class)
                .setParameter("id", id)
                .getSingleResult();
        if (user == null) {
            throw new IllegalArgumentException("No such user with id=%s".formatted(id));
        }
        return user;
    }

    public List<User> findAll(Session session) {
        return session.createQuery("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.accountList", User.class).stream().toList();
    }

    private String validateLogin(String login) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("login must not be blank");
        }
        return login.trim();
    }
}
