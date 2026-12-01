package com.sawaron.vancebank.controller;


import com.sawaron.vancebank.dto.AmountRequest;
import com.sawaron.vancebank.dto.CreateAccountRequest;
import com.sawaron.vancebank.dto.TransferRequest;
import com.sawaron.vancebank.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;


    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{id}/balance")
    public BigDecimal getBalance(@PathVariable Long id) {
        return accountService.getBalance(id);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping("/transfer")
    public void transfer(@Valid @RequestBody TransferRequest transferRequest) {
        accountService.transfer(transferRequest.fromId(), transferRequest.toId(), transferRequest.amount());
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping("/{id}/deposit")
    public void deposit(@PathVariable Long id, @Valid @RequestBody AmountRequest amountRequest) {
        accountService.deposit(id, amountRequest.amount());
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping("/{id}/withdraw")
    public void withdraw(@PathVariable Long id, @Valid @RequestBody AmountRequest amountRequest) {
        accountService.withdraw(id, amountRequest.amount());
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createAccount(@Valid @RequestBody CreateAccountRequest createAccountRequest) {
        accountService.createAccount(createAccountRequest);
    }


}
