package com.example.project3.Controller;

import com.example.project3.Api.ApiResponse;
import com.example.project3.DTOIN.CustomerDTOIN;
import com.example.project3.DTOOUT.CustomerDTOOUT;
import com.example.project3.Model.User;
import com.example.project3.Service.CustomerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Customers")
@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping("/add-customer")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse addCustomer(@RequestBody @Valid CustomerDTOIN request) {
        customerService.addCustomer(request);
        return new ApiResponse("Customer registered successfully");
    }

    @GetMapping("/get-all")
    public List<CustomerDTOOUT> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/get")
    public CustomerDTOOUT getMyProfile(@AuthenticationPrincipal User user) {
        return customerService.getCustomerById(user.getId());
    }

    @PutMapping("/update/{customerId}")
    public ApiResponse updateCustomer(@AuthenticationPrincipal User user, @PathVariable Integer customerId,
                                      @RequestBody @Valid CustomerDTOIN request) {
        customerService.updateCustomer(user.getId(), customerId, request);
        return new ApiResponse("Customer updated successfully");
    }

    @DeleteMapping("/delete/{customerId}")
    public ApiResponse deleteCustomer(@AuthenticationPrincipal User user, @PathVariable Integer customerId) {
        customerService.deleteCustomer(user.getId(), customerId);
        return new ApiResponse("Customer deleted successfully");
    }
}
