package com.example.project3.Controller;

import com.example.project3.Api.ApiResponse;
import com.example.project3.Model.Account;
import com.example.project3.Model.User;
import com.example.project3.Service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/add")
    public ResponseEntity<?> addAccount(@AuthenticationPrincipal User user, @RequestBody @Valid Account account){
        accountService.addAccount(user.getCustomer().getId(),account);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Account have been added successfully"));
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAllAccounts(@AuthenticationPrincipal User user){
        return ResponseEntity.status(HttpStatus.OK).body(accountService.getAllAccount());
    }

    @GetMapping("/get")
    public ResponseEntity<?> getAccountsByID(@AuthenticationPrincipal User user){
        return ResponseEntity.status(HttpStatus.OK).body(accountService.getAccountsByID(user.getCustomer().getId()));
    }

    @PutMapping("/update/{accountId}")
    public ResponseEntity<?> updateAccount(@AuthenticationPrincipal User user, @PathVariable Integer accountId,@RequestBody @Valid Account account){
        accountService.updateAccount(user.getCustomer().getId(),accountId,account);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Account have been updated successfully"));
    }

    @DeleteMapping("/delete/{accountId}")
    public ResponseEntity<?> deleteAccount(@AuthenticationPrincipal User user, @PathVariable Integer accountId){
        accountService.deleteAccount(user.getCustomer().getId(),accountId);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Account added successfully"));
    }

    @PutMapping("/active-account/{accountId}")
    public ResponseEntity<?> activateAccount(@AuthenticationPrincipal User user, @PathVariable Integer accountId){
        accountService.activateAccount(user.getCustomer().getId(),accountId);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Account activated successfully"));
    }

    @PutMapping("/withdraw/{accountId}/{funds}")
    public ResponseEntity<?> withdrawFunds(@AuthenticationPrincipal User user, @PathVariable Integer accountId,@PathVariable Double funds){
        accountService.withdrawFundsFromAccount(user.getCustomer().getId(),accountId,funds);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("successfully withdrawn"));
    }

    @PutMapping("/deposit/{accountId}/{funds}")
    public ResponseEntity<?> depositFunds(@AuthenticationPrincipal User user, @PathVariable Integer accountId, @PathVariable Double funds){
        accountService.depositFundsFromAccount(user.getCustomer().getId(),accountId,funds);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("successfully deposited"));
    }

    @PutMapping("/transfer/{fromAccountId}/{toAccountId}/{funds}")
    public ResponseEntity<?> transferFunds(@AuthenticationPrincipal User user, @PathVariable Integer fromAccountId, @PathVariable Integer toAccountId, @PathVariable Double funds){
        accountService.transferFundsBetweenAccounts(user.getCustomer().getId(),fromAccountId,toAccountId,funds);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("funds have been transferred to successfully"));
    }

    @PutMapping("/block-account/{accountId}")
    public ResponseEntity<?> blockAccount(@AuthenticationPrincipal User user, @PathVariable Integer accountId){
        accountService.blockAccount(user.getCustomer().getId(),accountId);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("blocked successfully"));
    }
}