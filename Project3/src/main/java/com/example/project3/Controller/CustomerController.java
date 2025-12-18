package com.example.project3.Controller;

import com.example.project3.Api.ApiResponse;
import com.example.project3.DTOIN.CustomerDTOIN;
import com.example.project3.Model.User;
import com.example.project3.Service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping("/add-customer")
    public ResponseEntity<?> AddCustomer(@RequestBody @Valid CustomerDTOIN customerDTOIn){
        customerService.AddCustomer(customerDTOIn);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("added successfully"));
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAllCustomer(@AuthenticationPrincipal User user){
        return ResponseEntity.status(HttpStatus.OK).body(customerService.getAllCustomers());
    }

    @GetMapping("/get")
    public ResponseEntity<?> getCustomerById(@AuthenticationPrincipal User user){
        return ResponseEntity.status(HttpStatus.OK).body(customerService.getCustomerById(user.getCustomer().getId()));
    }

    @PutMapping("/update/{customerId}")
    public ResponseEntity<?> updateCustomer(@AuthenticationPrincipal User user, @PathVariable Integer customerId,@RequestBody @Valid CustomerDTOIN customerDTOIn){
        customerService.updateCustomer(user.getCustomer().getId(),customerId,customerDTOIn);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("updated successfully"));
    }

    @DeleteMapping("/delete/{customerId}")
    public ResponseEntity<?> deleteCustomer(@AuthenticationPrincipal User user, @PathVariable Integer customerId){
        customerService.deleteCustomer(user.getCustomer().getId(),customerId);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("deleted successfully"));
    }


}