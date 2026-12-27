package com.example.project3;

import com.example.project3.Api.ApiException;
import com.example.project3.Model.Account;
import com.example.project3.Model.Customer;
import com.example.project3.Model.User;
import com.example.project3.Repository.AccountRepo;
import com.example.project3.Repository.CustomerRepo;
import com.example.project3.Repository.UserRepo;
import com.example.project3.Service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:concurrent;MODE=MySQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000")
class ConcurrentTransferTest {

    @Autowired
    private AccountService accountService;
    @Autowired
    private AccountRepo accountRepo;
    @Autowired
    private CustomerRepo customerRepo;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private TransactionTemplate transaction;

    private Account first;
    private Account second;

    @BeforeEach
    void createAccounts() {
        accountRepo.deleteAll();
        userRepo.deleteAll();
        first = account("first", "1111-1111-1111-1111");
        second = account("second", "2222-2222-2222-2222");
    }

    @Test
    void sameMoneyCannotBeSpentTwice() throws Exception {
        List<Callable<Boolean>> withdrawals = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            withdrawals.add(() -> succeeds(() ->
                    accountService.withdraw(first.getCustomer().getId(), first.getId(), new BigDecimal("10.00"))));
        }

        assertThat(runTogether(withdrawals)).isEqualTo(10);
        assertThat(balance(first)).isEqualByComparingTo("0.00");
    }

    @Test
    void oppositeTransfersNeitherDeadlockNorLoseMoney() throws Exception {
        List<Callable<Boolean>> transfers = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            Account from = i % 2 == 0 ? first : second;
            Account to = i % 2 == 0 ? second : first;
            transfers.add(() -> succeeds(() ->
                    accountService.transfer(from.getCustomer().getId(), from.getId(), to.getId(), new BigDecimal("1.00"))));
        }

        assertThat(runTogether(transfers)).isEqualTo(20);
        assertThat(balance(first)).isEqualByComparingTo("100.00");
        assertThat(balance(second)).isEqualByComparingTo("100.00");
    }

    private long runTogether(List<Callable<Boolean>> tasks) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            long succeeded = 0;
            for (Future<Boolean> result : pool.invokeAll(tasks)) {
                if (result.get()) {
                    succeeded++;
                }
            }
            return succeeded;
        } finally {
            pool.shutdownNow();
        }
    }

    // Only a business refusal counts as "no". Anything else, such as a deadlock, fails the test.
    private boolean succeeds(Runnable action) {
        try {
            action.run();
            return true;
        } catch (ApiException e) {
            return false;
        }
    }

    private BigDecimal balance(Account account) {
        return accountRepo.findById(account.getId()).orElseThrow().getBalance();
    }

    private Account account(String username, String number) {
        return transaction.execute(status -> {
            User user = userRepo.save(new User(null, username, "x", "Test", username + "@example.com", "CUSTOMER", null, null));
            Customer customer = customerRepo.save(new Customer(null, "0500000000", user, null));
            return accountRepo.save(new Account(null, number, new BigDecimal("100.00"), true, customer));
        });
    }
}
