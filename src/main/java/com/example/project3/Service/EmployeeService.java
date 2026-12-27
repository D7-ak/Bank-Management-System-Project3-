package com.example.project3.Service;

import com.example.project3.Api.ApiException;
import com.example.project3.DTOIN.EmployeeDTOIN;
import com.example.project3.DTOOUT.EmployeeDTOOUT;
import com.example.project3.Model.Employee;
import com.example.project3.Model.User;
import com.example.project3.Repository.EmployeeRepo;
import com.example.project3.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final UserRepo userRepo;
    private final EmployeeRepo employeeRepo;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void addEmployee(EmployeeDTOIN dto) {
        User user = userRepo.save(new User(null, dto.getUsername(), passwordEncoder.encode(dto.getPassword()),
                dto.getName(), dto.getEmail(), "EMPLOYEE", null, null));
        employeeRepo.save(new Employee(null, dto.getPosition(), dto.getSalary(), user));
    }

    @Transactional(readOnly = true)
    public List<EmployeeDTOOUT> getAllEmployees() {
        return employeeRepo.findAll().stream().map(EmployeeDTOOUT::from).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeDTOOUT getEmployeeById(Integer employeeId) {
        return EmployeeDTOOUT.from(findEmployee(employeeId));
    }

    @Transactional
    public void updateEmployee(Integer employeeId, EmployeeDTOIN dto) {
        Employee employee = findEmployee(employeeId);
        User user = employee.getUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        employee.setPosition(dto.getPosition());
        employee.setSalary(dto.getSalary());
    }

    @Transactional
    public void deleteEmployee(Integer employeeId) {
        userRepo.delete(findEmployee(employeeId).getUser());
    }

    private Employee findEmployee(Integer employeeId) {
        Employee employee = employeeRepo.findEmployeeById(employeeId);
        if (employee == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Employee not found");
        }
        return employee;
    }
}
