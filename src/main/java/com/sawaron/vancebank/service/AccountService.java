package com.sawaron.vancebank.service;


import com.sawaron.vancebank.dto.CreateAccountRequest;
import com.sawaron.vancebank.entity.Account;
import com.sawaron.vancebank.entity.User;
import com.sawaron.vancebank.exception.NotEnoughException;
import com.sawaron.vancebank.exception.NotFoundException;
import com.sawaron.vancebank.repository.AccountRepository;
import com.sawaron.vancebank.repository.UserRepository;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountService(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Transfer for yourself doesnt work");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        Long first = Math.min(fromId, toId);
        Long second = Math.max(fromId, toId);
        Account from = accountRepository.findByIdForUpdate(first).orElseThrow(() -> new NotFoundException("Account not found"));
        Account to = accountRepository.findByIdForUpdate(second).orElseThrow(() -> new NotFoundException("Account not found"));

        if (from.getId().compareTo(fromId) != 0) {
            Account tempe = from;
            from = to;
            to = tempe;
        }
        if (from.getBalance().compareTo(amount) >= 0) {
            from.setBalance(from.getBalance().subtract(amount));
            to.setBalance(to.getBalance().add(amount));
        } else {
            throw new NotEnoughException("Not enough balance");
        }
    }

    @Transactional
    public void deposit(Long toId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        Account to = accountRepository.findByIdForUpdate(toId).orElseThrow(() -> new NotFoundException("Account not found"));

        to.setBalance(to.getBalance().add(amount));

    }

    @Transactional
    public void withdraw(Long fromId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        Account from = accountRepository.findByIdForUpdate(fromId).orElseThrow(() -> new NotFoundException("Account not found"));

        if (from.getBalance().compareTo(amount) < 0) {
            throw new NotEnoughException("Not enough balance");
        }

        from.setBalance(from.getBalance().subtract(amount));
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long accountId) {
        Account ac = accountRepository.findById(accountId).orElseThrow(() -> new NotFoundException("Account not found"));

        return ac.getBalance();
    }

    @Transactional
    public void createAccount(CreateAccountRequest createAccountRequest) {
        if (createAccountRequest == null || createAccountRequest.userId() == null) {
            throw new IllegalArgumentException("UserId is required");
        }

        User user = userRepository.findById(createAccountRequest.userId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        Account account = new Account();
        account.setUser(user);
        account.setBalance(BigDecimal.ZERO);
        accountRepository.save(account);
    }


}
