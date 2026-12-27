package com.example.project3.DTOOUT;

import com.example.project3.Model.Customer;
import com.example.project3.Model.User;

public record CustomerDTOOUT(Integer id, String username, String name, String email, String role, String phoneNumber) {

    public static CustomerDTOOUT from(Customer customer) {
        User user = customer.getUser();
        return new CustomerDTOOUT(customer.getId(), user.getUsername(), user.getName(), user.getEmail(),
                user.getRole(), customer.getPhoneNumber());
    }
}
