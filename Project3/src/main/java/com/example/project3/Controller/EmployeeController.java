package com.example.project3.Controller;

import com.example.project3.Api.ApiResponse;
import com.example.project3.DTOIN.EmployeeDTOIN;
import com.example.project3.Model.User;
import com.example.project3.Service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping("/add-employee")
    public ResponseEntity<?> AddEmployee(@RequestBody @Valid EmployeeDTOIN employeeDTOIn){
        employeeService.AddEmployee(employeeDTOIn);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("added successfully"));
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAllEmployee(@AuthenticationPrincipal User user){
        return ResponseEntity.status(HttpStatus.OK).body(employeeService.getAllEmployees());
    }

    @GetMapping("/get")
    public ResponseEntity<?> getEmployeeById(@AuthenticationPrincipal User user){
        return ResponseEntity.status(HttpStatus.OK).body(employeeService.getEmployeeById(user.getEmployee().getId()));
    }

    @PutMapping("/update/{employeeId}")
    public ResponseEntity<?> updateEmployee(@AuthenticationPrincipal User user, @PathVariable Integer employeeId,@RequestBody @Valid EmployeeDTOIN employeeDTOIn){
        employeeService.updateEmployee(user.getEmployee().getId(),employeeId,employeeDTOIn);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("updated successfully"));
    }

    @DeleteMapping("/delete/{employeeId}")
    public ResponseEntity<?> deleteEmployee(@AuthenticationPrincipal User user, @PathVariable Integer employeeId){
        employeeService.deleteEmployee(user.getEmployee().getId(),employeeId);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("deleted successfully"));
    }
}