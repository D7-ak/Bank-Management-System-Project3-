package com.example.project3.Service;


import com.example.project3.Api.ApiException;
import com.example.project3.Model.Account;
import com.example.project3.Model.Customer;
import com.example.project3.Repository.AccountRepo;
import com.example.project3.Repository.CustomerRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepo accountRepo;
    private final CustomerRepo customerRepo;

    public void addAccount(Integer customerId, Account account){
        Customer customer=customerRepo.findCustomerById(customerId);
        if (customer==null){
            throw new ApiException("Customer ID not found");
        }
        account.setIsActive(false);
        account.setCustomer(customer);
        accountRepo.save(account);
    }

    public List<Account> getAllAccount(){
        return accountRepo.findAll();
    }

    public List<Account> getAccountsByID(Integer customerId){
        Customer customer=customerRepo.findCustomerById(customerId);
        if (customer==null){
            throw new ApiException("Customer not found");
        }
        return accountRepo.findAccountsByCustomer_Id(customerId);
    }

    private Account checkAccount(Integer customerId, Integer accountId) {
        Customer customer=customerRepo.findCustomerById(customerId);
        if (customer==null){
            throw new ApiException("Customer not found");
        }
        Account account =accountRepo.findAccountsByIdAndCustomer_Id(accountId,customer.getId());
        if (account==null){
            throw new ApiException("Account not found");
        }
        return account;
    }
    public void updateAccount(Integer customerId, Integer oldAccountId, Account newAccount){
        Customer customer=customerRepo.findCustomerById(customerId);
        if (customer==null){
            throw new ApiException("Customer not found");
        }
        Account oldAccount =accountRepo.findAccountsByIdAndCustomer_Id(oldAccountId,customer.getId());
        if (oldAccount ==null){
            throw new ApiException("Account not found");
        }
        oldAccount.setBalance(newAccount.getBalance());
        oldAccount.setIsActive(newAccount.getIsActive());
        accountRepo.save(oldAccount);
    }

    public void deleteAccount(Integer customerId, Integer accountId){
        Customer customer=customerRepo.findCustomerById(customerId);
        if (customer==null){
            throw new ApiException("Customer not found");
        }
        Account oldAccount =accountRepo.findAccountsByIdAndCustomer_Id(accountId,customer.getId());
        if (oldAccount ==null){
            throw new ApiException("Account not found");
        }
        accountRepo.delete(oldAccount);
    }

    public void activateAccount(Integer customerId, Integer accountId){
        Customer customer=customerRepo.findCustomerById(customerId);
        if (customer==null){
            throw new ApiException("Customer not found");
        }
        Account oldAccount =accountRepo.findAccountsByIdAndCustomer_Id(accountId,customer.getId());
        if (oldAccount ==null){
            throw new ApiException("Account not found");
        }
        oldAccount.setIsActive(true);
        accountRepo.save(oldAccount);
    }

    public void withdrawFundsFromAccount(Integer customerId, Integer accountId, Double funds) {
        Customer customer = customerRepo.findCustomerById(customerId);
        if (customer == null) {
            throw new ApiException("Customer not found");
        }
        Account account = accountRepo.findAccountsByIdAndCustomer_Id(accountId, customer.getId());
        if (account == null) {
            throw new ApiException("Account not found");
        }
        if (account.getIsActive().equals(false)) {
            throw new ApiException("You need to activate your account first");
        }
        if (funds > account.getBalance()) {
            throw new ApiException("You don't have sufficient funds for this operation");
        }
        account.setBalance(account.getBalance() - funds);
        accountRepo.save(account);
    }

    public void depositFundsFromAccount(Integer customerId, Integer accountId, Double funds){
        Customer customer = customerRepo.findCustomerById(customerId);
        if (customer == null) {
            throw new ApiException("Customer not found");
        }
        Account account = accountRepo.findAccountsByIdAndCustomer_Id(accountId, customer.getId());
        if (account == null) {
            throw new ApiException("Account not found");
        }
        if (account.getIsActive().equals(false)){
            throw new ApiException("You need to activate your account first");
        }
        account.setBalance(account.getBalance()+funds);
        accountRepo.save(account);
    }
    public void transferFundsBetweenAccounts(Integer customerId, Integer fromAccountId, Integer toAccountId, Double funds){
        Customer customer = customerRepo.findCustomerById(customerId);
        if (customer == null) {
            throw new ApiException("Customer ID found");
        }
        Account fromAccount = accountRepo.findAccountsByIdAndCustomer_Id(fromAccountId, customer.getId());
        if (fromAccount == null) {
            throw new ApiException("Account ID found");
        }
        Account toAccount=accountRepo.findAccountById(toAccountId);
        if (toAccount==null){
            throw new ApiException("account you trying to transfer was not found");
        }
        if (fromAccount.getIsActive().equals(false)){
            throw new ApiException("activate the account first");
        }
        if (funds>fromAccount.getBalance()){
            throw new ApiException("no sufficient funds");
        }
        fromAccount.setBalance(fromAccount.getBalance()-funds);
        toAccount.setBalance(toAccount.getBalance()+funds);
        accountRepo.save(fromAccount);
        accountRepo.save(toAccount);
    }

    public void blockAccount(Integer customerId, Integer accountId){
        Customer customer = customerRepo.findCustomerById(customerId);
        if (customer == null) {
            throw new ApiException("Customer ID found");
        }
        Account account = accountRepo.findAccountsByIdAndCustomer_Id(accountId, customer.getId());
        if (account == null) {
            throw new ApiException("Account ID found");
        }        account.setIsActive(false);
        accountRepo.save(account);
    }
}