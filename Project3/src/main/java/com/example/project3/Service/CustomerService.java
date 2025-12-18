package com.example.project3.Service;


import com.example.project3.Api.ApiException;
import com.example.project3.DTOIN.CustomerDTOIN;
import com.example.project3.DTOOUT.CustomerDTOOT;
import com.example.project3.Model.Customer;
import com.example.project3.Model.User;
import com.example.project3.Repository.CustomerRepo;
import com.example.project3.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final UserRepo userRepo;
    private final CustomerRepo customerRepo;

    public void AddCustomer(CustomerDTOIN customerDTOIn){
        String hash=new BCryptPasswordEncoder().encode(customerDTOIn.getPassword());
        User user=new User(null, customerDTOIn.getUsername(), hash, customerDTOIn.getName(), customerDTOIn.getEmail(), "CUSTOMER",null,null);
        userRepo.save(user);
        Customer customer =new Customer(null, customerDTOIn.getPhoneNumber(), user,null);
        customerRepo.save(customer);
    }

    public List<CustomerDTOOT> getAllCustomers(){
        List<Customer> customers = customerRepo.findAll();
        List<CustomerDTOOT> customerDTOOuts =new ArrayList<>();
        for (Customer customer : customers){
            customerDTOOuts.add(new CustomerDTOOT(customer.getUser().getUsername(), customer.getUser().getName(), customer.getUser().getEmail(), customer.getUser().getRole(), customer.getPhoneNumber()));
        }
        return customerDTOOuts;
    }

    public CustomerDTOOT getCustomerById(Integer customerId){
        Customer customer = customerRepo.findCustomerById(customerId);
        if (customer ==null){
            throw new ApiException("Customer not found");
        }
        return new CustomerDTOOT(customer.getUser().getUsername(), customer.getUser().getName(), customer.getUser().getEmail(), customer.getUser().getRole(), customer.getPhoneNumber());
    }

    public void updateCustomer(Integer customerId, Integer oldCustomerId, CustomerDTOIN customerDTOIn){
        Customer oldCustomer = customerRepo.findCustomerById(oldCustomerId);
        if (oldCustomer ==null){
            throw new ApiException("Customer not found");
        }
        if (customerId.equals(oldCustomer.getId())){
            throw new ApiException("You don't own this customer");
        }
        User user= oldCustomer.getUser();
        user.setUsername(customerDTOIn.getUsername());
        user.setName(customerDTOIn.getName());
        user.setEmail(customerDTOIn.getEmail());
        userRepo.save(user);

        oldCustomer.setPhoneNumber(customerDTOIn.getPhoneNumber());
        customerRepo.save(oldCustomer);
    }

    public void deleteCustomer(Integer requestCustomerId, Integer customerId){
        Customer customer = customerRepo.findCustomerById(customerId);
        if (customer ==null){
            throw new ApiException("Customer not found");
        }
        if (requestCustomerId.equals(customer.getId())){
            throw new ApiException("You don't own this customer");
        }
        userRepo.delete(customer.getUser());
    }
}
