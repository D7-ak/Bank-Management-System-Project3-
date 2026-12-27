package com.example.project3.Service;

import com.example.project3.Api.ApiException;
import com.example.project3.DTOIN.CustomerDTOIN;
import com.example.project3.DTOOUT.CustomerDTOOUT;
import com.example.project3.Model.Customer;
import com.example.project3.Model.User;
import com.example.project3.Repository.AccountRepo;
import com.example.project3.Repository.CustomerRepo;
import com.example.project3.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final UserRepo userRepo;
    private final CustomerRepo customerRepo;
    private final AccountRepo accountRepo;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void addCustomer(CustomerDTOIN dto) {
        User user = userRepo.save(new User(null, dto.getUsername(), passwordEncoder.encode(dto.getPassword()),
                dto.getName(), dto.getEmail(), "CUSTOMER", null, null));
        customerRepo.save(new Customer(null, dto.getPhoneNumber(), user, null));
    }

    @Transactional(readOnly = true)
    public List<CustomerDTOOUT> getAllCustomers() {
        return customerRepo.findAll().stream().map(CustomerDTOOUT::from).toList();
    }

    @Transactional(readOnly = true)
    public CustomerDTOOUT getCustomerById(Integer customerId) {
        return CustomerDTOOUT.from(findCustomer(customerId));
    }

    @Transactional
    public void updateCustomer(Integer loggedInId, Integer customerId, CustomerDTOIN dto) {
        requireSelf(loggedInId, customerId);
        Customer customer = findCustomer(customerId);
        User user = customer.getUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        customer.setPhoneNumber(dto.getPhoneNumber());
    }

    @Transactional
    public void deleteCustomer(Integer loggedInId, Integer customerId) {
        requireSelf(loggedInId, customerId);
        Customer customer = findCustomer(customerId);
        boolean hasMoney = accountRepo.findAccountsByCustomer_Id(customerId).stream()
                .anyMatch(account -> account.getBalance().signum() != 0);
        if (hasMoney) {
            throw new ApiException("Empty your accounts before deleting your profile");
        }
        userRepo.delete(customer.getUser());
    }

    private void requireSelf(Integer loggedInId, Integer customerId) {
        if (!loggedInId.equals(customerId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only change your own profile");
        }
    }

    private Customer findCustomer(Integer customerId) {
        Customer customer = customerRepo.findCustomerById(customerId);
        if (customer == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Customer not found");
        }
        return customer;
    }
}
