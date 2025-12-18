package com.example.project3.Service;


import com.example.project3.Api.ApiException;
import com.example.project3.DTOIN.EmployeeDTOIN;
import com.example.project3.DTOOUT.EmployeeDTOOUT;
import com.example.project3.Model.Employee;
import com.example.project3.Model.User;
import com.example.project3.Repository.EmployeeRepo;
import com.example.project3.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final UserRepo userRepo;
    private final EmployeeRepo employeeRepo;

    public void AddEmployee(EmployeeDTOIN employeeDTOIn){
        String hash=new BCryptPasswordEncoder().encode(employeeDTOIn.getPassword());
        User user=new User(null, employeeDTOIn.getUsername(), hash, employeeDTOIn.getName(), employeeDTOIn.getEmail(), "EMPLOYEE",null,null);
        userRepo.save(user);
        Employee employee=new Employee(null, employeeDTOIn.getPosition(), employeeDTOIn.getSalary(), user);
        employeeRepo.save(employee);
    }

    public List<EmployeeDTOOUT> getAllEmployees(){
        List<Employee> employees = employeeRepo.findAll();
        List<EmployeeDTOOUT> employeeDTOOuts=new ArrayList<>();
        for (Employee employee: employees){
            employeeDTOOuts.add(new EmployeeDTOOUT(employee.getUser().getUsername(),employee.getUser().getName(),employee.getUser().getEmail(),employee.getUser().getRole(),employee.getPosition(),employee.getSalary()));
        }
        return employeeDTOOuts;
    }

    public EmployeeDTOOUT getEmployeeById(Integer employeeId){
        Employee employee= employeeRepo.findEmployeeById(employeeId);
        if (employee==null){
            throw new ApiException("Employee not found");
        }
        return new EmployeeDTOOUT(employee.getUser().getUsername(),employee.getUser().getName(),employee.getUser().getEmail(),employee.getUser().getRole(),employee.getPosition(),employee.getSalary());
    }

    public void updateEmployee(Integer employeeId, Integer oldEmployeeId, EmployeeDTOIN employeeDTOIn){
        Employee oldEmployee= employeeRepo.findEmployeeById(oldEmployeeId);
        if (oldEmployee==null){
            throw new ApiException("Employee not found");
        }
        if (employeeId.equals(oldEmployee.getId())){
            throw new ApiException("You don't own this employee");
        }
        User user=oldEmployee.getUser();
        user.setUsername(employeeDTOIn.getUsername());
        user.setName(employeeDTOIn.getName());
        user.setEmail(employeeDTOIn.getEmail());
        userRepo.save(user);

        oldEmployee.setPosition(employeeDTOIn.getPosition());
        oldEmployee.setSalary(employeeDTOIn.getSalary());
        employeeRepo.save(oldEmployee);
    }

    public void deleteEmployee(Integer requestEmployeeId, Integer employeeId){
        Employee employee= employeeRepo.findEmployeeById(employeeId);
        if (employee==null){
            throw new ApiException("Employee not found");
        }
        if (requestEmployeeId.equals(employee.getId())){
            throw new ApiException("You don't own this employee");
        }
        userRepo.delete(employee.getUser());
    }
}