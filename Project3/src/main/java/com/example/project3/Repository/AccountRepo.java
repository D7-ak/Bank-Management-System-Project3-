package com.example.project3.Repository;

import com.example.project3.Model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountRepo extends JpaRepository<Account,Integer> {

    Account findAccountById(Integer id);

    List<Account> findAccountsByCustomer_Id(Integer customerId);

    Account findAccountsByIdAndCustomer_Id(Integer id, Integer customerId);

    //todo:  check DG
}
