package com.example.project3.DTOOUT;

import com.example.project3.Model.Employee;
import com.example.project3.Model.User;

import java.math.BigDecimal;

public record EmployeeDTOOUT(Integer id, String username, String name, String email, String role, String position,
                             BigDecimal salary) {

    public static EmployeeDTOOUT from(Employee employee) {
        User user = employee.getUser();
        return new EmployeeDTOOUT(employee.getId(), user.getUsername(), user.getName(), user.getEmail(),
                user.getRole(), employee.getPosition(), employee.getSalary());
    }
}
