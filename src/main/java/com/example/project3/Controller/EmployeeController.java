package com.example.project3.Controller;

import com.example.project3.Api.ApiResponse;
import com.example.project3.DTOIN.EmployeeDTOIN;
import com.example.project3.DTOOUT.EmployeeDTOOUT;
import com.example.project3.Model.User;
import com.example.project3.Service.EmployeeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Employees")
@RestController
@RequestMapping("/api/v1/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping("/add-employee")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse addEmployee(@RequestBody @Valid EmployeeDTOIN request) {
        employeeService.addEmployee(request);
        return new ApiResponse("Employee added successfully");
    }

    @GetMapping("/get-all")
    public List<EmployeeDTOOUT> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @GetMapping("/get")
    public EmployeeDTOOUT getMyProfile(@AuthenticationPrincipal User user) {
        return employeeService.getEmployeeById(user.getId());
    }

    @PutMapping("/update/{employeeId}")
    public ApiResponse updateEmployee(@PathVariable Integer employeeId, @RequestBody @Valid EmployeeDTOIN request) {
        employeeService.updateEmployee(employeeId, request);
        return new ApiResponse("Employee updated successfully");
    }

    @DeleteMapping("/delete/{employeeId}")
    public ApiResponse deleteEmployee(@PathVariable Integer employeeId) {
        employeeService.deleteEmployee(employeeId);
        return new ApiResponse("Employee deleted successfully");
    }
}
