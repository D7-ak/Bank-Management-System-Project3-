package com.example.project3.Controller;

import com.example.project3.Api.ApiResponse;
import com.example.project3.DTOIN.AmountDTOIN;
import com.example.project3.DTOIN.TransferDTOIN;
import com.example.project3.DTOOUT.AccountDTOOUT;
import com.example.project3.Model.User;
import com.example.project3.Service.AccountService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Accounts")
@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/add")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountDTOOUT addAccount(@AuthenticationPrincipal User user) {
        return accountService.addAccount(user.getId());
    }

    @GetMapping("/get")
    public List<AccountDTOOUT> getMyAccounts(@AuthenticationPrincipal User user) {
        return accountService.getCustomerAccounts(user.getId());
    }

    @DeleteMapping("/delete/{accountId}")
    public ApiResponse deleteAccount(@AuthenticationPrincipal User user, @PathVariable Integer accountId) {
        accountService.deleteAccount(user.getId(), accountId);
        return new ApiResponse("Account deleted successfully");
    }

    @PutMapping("/deposit/{accountId}")
    public AccountDTOOUT deposit(@AuthenticationPrincipal User user, @PathVariable Integer accountId,
                                 @RequestBody @Valid AmountDTOIN request) {
        return accountService.deposit(user.getId(), accountId, request.amount());
    }

    @PutMapping("/withdraw/{accountId}")
    public AccountDTOOUT withdraw(@AuthenticationPrincipal User user, @PathVariable Integer accountId,
                                  @RequestBody @Valid AmountDTOIN request) {
        return accountService.withdraw(user.getId(), accountId, request.amount());
    }

    @PutMapping("/transfer")
    public AccountDTOOUT transfer(@AuthenticationPrincipal User user, @RequestBody @Valid TransferDTOIN request) {
        return accountService.transfer(user.getId(), request.fromAccountId(), request.toAccountId(), request.amount());
    }

    @GetMapping("/get-all")
    public List<AccountDTOOUT> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @PutMapping("/active-account/{accountId}")
    public ApiResponse activateAccount(@PathVariable Integer accountId) {
        accountService.setActive(accountId, true);
        return new ApiResponse("Account activated successfully");
    }

    @PutMapping("/block-account/{accountId}")
    public ApiResponse blockAccount(@PathVariable Integer accountId) {
        accountService.setActive(accountId, false);
        return new ApiResponse("Account blocked successfully");
    }
}
