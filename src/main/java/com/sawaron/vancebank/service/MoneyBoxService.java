package com.sawaron.vancebank.service;

import com.sawaron.vancebank.dto.MoneyBoxRequest;
import com.sawaron.vancebank.dto.MoneyBoxResponse;
import com.sawaron.vancebank.entity.Account;
import com.sawaron.vancebank.entity.MoneyBox;
import com.sawaron.vancebank.exception.NotFoundException;
import com.sawaron.vancebank.repository.AccountRepository;
import com.sawaron.vancebank.repository.MoneyBoxRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;


@Service
public class MoneyBoxService {
    private final MoneyBoxRepository moneyBoxRepository;
    private final AccountService accountService;
    private final AccountRepository accountRepository;

    public MoneyBoxService(MoneyBoxRepository moneyBoxRepository, AccountService accountService, AccountRepository accountRepository) {
        this.moneyBoxRepository = moneyBoxRepository;
        this.accountService = accountService;
        this.accountRepository = accountRepository;
    }


    @Transactional
    public void depositMoneyBox(Long accountId, Long moneyBoxId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        MoneyBox moneybox = moneyBoxRepository.findById(moneyBoxId).orElseThrow(() -> new NotFoundException("MoneyBox not found"));

        if (!moneybox.getAccount().getId().equals(accountId)) {
            throw new NotFoundException("This is not your Account");
        }
        BigDecimal newBalance = moneybox.getBalance().add(amount);
        if (newBalance.compareTo(moneybox.getGoal()) > 0) {
            throw new IllegalArgumentException("Deposit exceeds moneybox goal");
        }
        accountService.withdraw(accountId, amount);
        moneybox.setBalance(moneybox.getBalance().add(amount));
        moneyBoxRepository.save(moneybox);
    }

    @Transactional
    public void returnMoneyBox(Long accountId, Long moneyBoxId) {
        MoneyBox moneyBox = moneyBoxRepository.findById(moneyBoxId).orElseThrow(() -> new NotFoundException("MoneyBox not found"));
        if (!moneyBox.getAccount().getId().equals(accountId)) {
            throw new NotFoundException("This is not your Account");
        }
        if (moneyBox.getBalance().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("MoneyBox is empty");
        }
        if (moneyBox.getBalance().compareTo(moneyBox.getGoal()) < 0) {
            throw new IllegalArgumentException("MoneyBox Balance does not match");
        }
        BigDecimal amountForReturn = moneyBox.getBalance();
        accountService.deposit(accountId, amountForReturn);
        moneyBox.setBalance(BigDecimal.ZERO);
        moneyBoxRepository.save(moneyBox);
    }

    @Transactional(readOnly = true)
    public MoneyBoxResponse getMoneyBox(Long accountId, Long moneyBoxId) {
        MoneyBox moneyBox = moneyBoxRepository.findById(moneyBoxId).orElseThrow(() -> new NotFoundException("MoneyBox not found"));
        if (!moneyBox.getAccount().getId().equals(accountId)) {
            throw new NotFoundException("This is not your Account");
        }
        return new MoneyBoxResponse(
                moneyBox.getId(),
                moneyBox.getName(),
                moneyBox.getDescription(),
                moneyBox.getGoal(),
                moneyBox.getBalance()
        );
    }

    @Transactional
    public void createMoneyBox(Long accountId, MoneyBoxRequest moneyBoxRequest) {
        if (moneyBoxRequest == null) {
            throw new IllegalArgumentException("Moneybox cannot be null");
        }
        if (moneyBoxRequest.name() == null || moneyBoxRequest.name().isBlank()) {
            throw new IllegalArgumentException("Moneybox name cannot be null");
        }
        if (moneyBoxRequest.goal() == null || moneyBoxRequest.goal().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Goal must be greater than zero");
        }
        Account ac = accountRepository.findById(accountId).orElseThrow(() -> new NotFoundException("Account not found"));

        BigDecimal startBalance = BigDecimal.ZERO;

        MoneyBox moneyBox = new MoneyBox();
        moneyBox.setAccount(ac);
        moneyBox.setName(moneyBoxRequest.name());
        moneyBox.setGoal(moneyBoxRequest.goal());
        moneyBox.setDescription(moneyBoxRequest.description());
        moneyBox.setBalance(startBalance);
        moneyBoxRepository.save(moneyBox);
    }
}
