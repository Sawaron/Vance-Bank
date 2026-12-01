package com.sawaron.vancebank.controller;

import com.sawaron.vancebank.dto.AmountRequest;
import com.sawaron.vancebank.dto.MoneyBoxRequest;
import com.sawaron.vancebank.dto.MoneyBoxResponse;
import com.sawaron.vancebank.service.MoneyBoxService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/accounts/{accountId}/moneyboxes")
public class MoneyBoxController {
    private final MoneyBoxService moneyBoxService;

    public MoneyBoxController(MoneyBoxService moneyBoxService) {
        this.moneyBoxService = moneyBoxService;
    }

    @PostMapping
    public ResponseEntity<Void> createMoneyBox(@PathVariable Long accountId,@Valid @RequestBody MoneyBoxRequest request ) {
        moneyBoxService.createMoneyBox(accountId,request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{moneyBoxId}")
    public ResponseEntity<MoneyBoxResponse> getMoneyBox(@PathVariable Long accountId, @PathVariable Long moneyBoxId) {
        return ResponseEntity.ok(moneyBoxService.getMoneyBox(accountId,moneyBoxId));
    }

    @PostMapping("/{moneyBoxId}/deposit")
    public ResponseEntity<Void> depositMoneyBox(@PathVariable Long accountId, @PathVariable Long moneyBoxId, @Valid @RequestBody AmountRequest amountRequest) {
        moneyBoxService.depositMoneyBox(accountId,moneyBoxId, amountRequest.amount());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{moneyBoxId}/return")
    public ResponseEntity<Void> returnMoneyBox(@PathVariable Long accountId, @PathVariable Long moneyBoxId) {
        moneyBoxService.returnMoneyBox(accountId,moneyBoxId);
        return ResponseEntity.ok().build();
    }
}
