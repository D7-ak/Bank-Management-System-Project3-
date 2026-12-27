package com.example.project3.Service;

import com.example.project3.Api.ApiException;
import com.example.project3.DTOOUT.AccountDTOOUT;
import com.example.project3.Model.Account;
import com.example.project3.Model.Customer;
import com.example.project3.Repository.AccountRepo;
import com.example.project3.Repository.CustomerRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepo accountRepo;
    private final CustomerRepo customerRepo;

    /** New accounts start empty and inactive. A staff member activates them. */
    @Transactional
    public AccountDTOOUT addAccount(Integer customerId) {
        Customer customer = customerRepo.findCustomerById(customerId);
        if (customer == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Customer not found");
        }
        Account account = new Account(null, newAccountNumber(), BigDecimal.ZERO.setScale(2), false, customer);
        return AccountDTOOUT.from(accountRepo.save(account));
    }

    @Transactional(readOnly = true)
    public List<AccountDTOOUT> getAllAccounts() {
        return accountRepo.findAll().stream().map(AccountDTOOUT::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AccountDTOOUT> getCustomerAccounts(Integer customerId) {
        return accountRepo.findAccountsByCustomer_Id(customerId).stream().map(AccountDTOOUT::from).toList();
    }

    @Transactional
    public void deleteAccount(Integer customerId, Integer accountId) {
        Account account = lockOwnedAccount(customerId, accountId);
        if (account.getBalance().signum() != 0) {
            throw new ApiException("Empty the account before deleting it");
        }
        accountRepo.delete(account);
    }

    @Transactional
    public void setActive(Integer accountId, boolean active) {
        lockAccount(accountId).setIsActive(active);
    }

    @Transactional
    public AccountDTOOUT deposit(Integer customerId, Integer accountId, BigDecimal amount) {
        requirePositive(amount);
        Account account = lockOwnedAccount(customerId, accountId);
        requireActive(account);
        account.setBalance(account.getBalance().add(amount));
        return AccountDTOOUT.from(account);
    }

    @Transactional
    public AccountDTOOUT withdraw(Integer customerId, Integer accountId, BigDecimal amount) {
        requirePositive(amount);
        Account account = lockOwnedAccount(customerId, accountId);
        requireActive(account);
        requireFunds(account, amount);
        account.setBalance(account.getBalance().subtract(amount));
        return AccountDTOOUT.from(account);
    }

    /** Both balances change in one transaction: either the whole transfer happens or none of it. */
    @Transactional
    public AccountDTOOUT transfer(Integer customerId, Integer fromAccountId, Integer toAccountId, BigDecimal amount) {
        requirePositive(amount);
        if (fromAccountId.equals(toAccountId)) {
            throw new ApiException("Choose two different accounts");
        }

        // Always lock the lower id first. Otherwise A->B and B->A at the same time could deadlock.
        Account from;
        Account to;
        if (fromAccountId < toAccountId) {
            from = lockOwnedAccount(customerId, fromAccountId);
            to = lockAccount(toAccountId);
        } else {
            to = lockAccount(toAccountId);
            from = lockOwnedAccount(customerId, fromAccountId);
        }

        requireActive(from);
        requireActive(to);
        requireFunds(from, amount);
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        return AccountDTOOUT.from(from);
    }

    private Account lockAccount(Integer accountId) {
        return accountRepo.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    // Someone else's account gives the same answer as a missing one, so ids can't be probed.
    private Account lockOwnedAccount(Integer customerId, Integer accountId) {
        Account account = lockAccount(accountId);
        if (!account.getCustomer().getId().equals(customerId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Account not found");
        }
        return account;
    }

    // Also checked on the request, but a negative transfer would steal money, so the service never trusts its caller.
    private void requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new ApiException("Amount must be greater than zero");
        }
    }

    private void requireActive(Account account) {
        if (!account.getIsActive()) {
            throw new ApiException("Account is not active");
        }
    }

    private void requireFunds(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new ApiException("Insufficient funds");
        }
    }

    private String newAccountNumber() {
        return "%04d-%04d-%04d-%04d".formatted(
                RANDOM.nextInt(10_000), RANDOM.nextInt(10_000), RANDOM.nextInt(10_000), RANDOM.nextInt(10_000));
    }
}
