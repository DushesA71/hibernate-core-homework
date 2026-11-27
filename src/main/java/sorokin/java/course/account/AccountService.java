package sorokin.java.course.account;

import org.hibernate.Session;
import org.springframework.stereotype.Component;
import sorokin.java.course.account.Account;
import sorokin.java.course.user.User;

import java.util.HashMap;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class AccountService {

    private int idCounter;
    private final Map<Integer, Account> accountMap;
    private final AccountProperties accountProperties;

    public AccountService(AccountProperties accountProperties) {
        this.idCounter = 0;
        this.accountMap = new HashMap<>();
        this.accountProperties = accountProperties;
    }

    public Account createAccount(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user must not be null");
        }
        Account newAccount = new Account(user, accountProperties.getDefaultAmount());
        return newAccount;
    }

    public Optional<Account> findAccountById(Integer id, Session session) {
        validatePositiveId(id, "account id");
        var account = session.createQuery("SELECT DISTINCT a FROM Account a WHERE a.id = :id", Account.class)
                .setParameter("id", id)
                .getSingleResult();
        return Optional.ofNullable(account);
    }

    public List<Account> getUserAccounts(Integer userId, Session session) {
        return session.createQuery("SELECT DISTINCT a FROM Account a", Account.class).stream().filter
                (it -> userId.equals(it.getUserId())).toList();
    }

    public void withdraw(Integer fromAccountId, Integer amount, Session session) {
        validatePositiveId(fromAccountId, "account id");
        validatePositiveAmount(amount);
        Account account = findAccountById(fromAccountId, session)
                .orElseThrow(() -> new IllegalArgumentException("No such account: id=%s".formatted(fromAccountId)));

        if (amount > account.getMoneyAmount()) {
            throw new IllegalArgumentException(
                    "insufficient funds on account id=%s, moneyAmount=%s, attempted withdraw=%s"
                            .formatted(account.getId(), account.getMoneyAmount(), amount)
            );
        }
        account.setMoneyAmount(account.getMoneyAmount() - amount);
    }

    public void deposit(Integer toAccountId, Integer amount, Session session) {
        validatePositiveId(toAccountId, "account id");
        validatePositiveAmount(amount);
        System.out.println("deposit" + amount + " to account " + toAccountId);
        Account account = findAccountById(toAccountId, session)
                .orElseThrow(() -> new IllegalArgumentException("No such account: id=%s".formatted(toAccountId)));

        account.setMoneyAmount(account.getMoneyAmount() + amount);
    }

    public Account closeAccount(Integer accountId, Session session) {
        validatePositiveId(accountId, "account id");
        Account accountToClose = findAccountById(accountId, session)
                .orElseThrow(() -> new IllegalArgumentException("No such account: id=%s".formatted(accountId)));
        var userId = accountToClose.getUserId();
        var userAccounts = getUserAccounts(userId, session);
        if (userAccounts.size() == 1) {
            throw new IllegalStateException("Can't close the only one account");
        }
        var accountToTransferMoney = userAccounts.stream()
                .filter(it -> it.getId() != accountId)
                .min(Comparator.comparingInt(Account::getId))
                .orElseThrow();

        var newAmount = Math.addExact(accountToTransferMoney.getMoneyAmount(), accountToClose.getMoneyAmount());
        accountToTransferMoney.setMoneyAmount(newAmount);
        accountMap.remove(accountId);
        return accountToClose;
    }

    public void transfer(int fromAccountId, int toAccountId, int amount, Session session) {
        validatePositiveId(fromAccountId, "source account id");
        validatePositiveId(toAccountId, "target account id");
        validatePositiveAmount(amount);
        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException("source and target account id must be different");
        }
        Account accountFrom = findAccountById(fromAccountId, session)
                .orElseThrow(() -> new IllegalArgumentException("No such account: id=%s".formatted(fromAccountId)));
        Account accountTo = findAccountById(toAccountId, session)
                .orElseThrow(() -> new IllegalArgumentException("No such account: id=%s".formatted(toAccountId)));

        if (amount > accountFrom.getMoneyAmount()) {
            throw new IllegalArgumentException(
                    "insufficient funds on account id=%s, moneyAmount=%s, attempted transfer=%s"
                            .formatted(accountFrom.getId(), accountFrom.getMoneyAmount(), amount)
            );
        }
        int amountToTransfer = accountTo.getUserId() == accountFrom.getUserId()
                ? amount
                : (int) Math.round(amount * (1 - accountProperties.getTransferCommission()));
        int sourceAfter = Math.subtractExact(accountFrom.getMoneyAmount(), amount);
        int targetAfter = Math.addExact(accountTo.getMoneyAmount(), amountToTransfer);
        accountFrom.setMoneyAmount(sourceAfter);
        accountTo.setMoneyAmount(targetAfter);
    }

    private void validatePositiveId(Integer id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(fieldName + " must be > 0");
        }
    }

    private void validatePositiveAmount(Integer amount) {
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }
    }
}
