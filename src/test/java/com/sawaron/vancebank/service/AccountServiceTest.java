package com.sawaron.vancebank.service;

import com.sawaron.vancebank.entity.Account;
import com.sawaron.vancebank.exception.NotEnoughException;
import com.sawaron.vancebank.exception.NotFoundException;
import com.sawaron.vancebank.repository.AccountRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

public class AccountServiceTest {

    @DisplayName("Перевод самому себе")
    @Test
    void transfer_throwsWhenSameAccount() {
        AccountService accountService = new AccountService(Mockito.mock(AccountRepository.class));

        assertThrows(IllegalArgumentException.class, () -> {
            accountService.transfer(5L, 5L, new BigDecimal("100"));
        });
    }

    @DisplayName("Перевод отрицательной суммы")
    @Test
    void transfer_throwsWhenAmountNotPositive() {
        AccountService accountService = new AccountService(Mockito.mock(AccountRepository.class));

        assertThrows(IllegalArgumentException.class, () -> {
            accountService.transfer(5L, 9L, new BigDecimal("-100"));
        });
    }

    @DisplayName("Перевод от большего id")
    @Test
    void transfer_whenSenderHasLargerId() {
        AccountRepository accountRepository = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepository);
        BigDecimal amount1 = new BigDecimal("1000.00");
        BigDecimal amount2 = new BigDecimal("500.00");

        BigDecimal expectedAccount5 = new BigDecimal("1300.00");
        BigDecimal expectedAccount9 = new BigDecimal("200.00");

        Account account5 = new Account();
        account5.setBalance(amount1);
        account5.setId(5L);

        Account account9 = new Account();
        account9.setBalance(amount2);
        account9.setId(9L);

        when(accountRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(account5));
        when(accountRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(account9));

        accountService.transfer(9L, 5L, new BigDecimal("300.00"));

        assertEquals(expectedAccount5, account5.getBalance());
        assertEquals(expectedAccount9, account9.getBalance());


    }
    @DisplayName("Перевод от меньшего id")
    @Test
    void transfer_whenSenderHasSmallerId(){
        AccountRepository accountRepository = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepository);
        BigDecimal amount1 = new BigDecimal("1000.00");
        BigDecimal amount2 = new BigDecimal("500.00");

        BigDecimal expectedAccount5 = new BigDecimal("700.00");
        BigDecimal expectedAccount9 = new BigDecimal("800.00");

        Account account5 = new Account();
        account5.setBalance(amount1);
        account5.setId(5L);

        Account account9 = new Account();
        account9.setBalance(amount2);
        account9.setId(9L);

        when(accountRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(account5));
        when(accountRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(account9));


        accountService.transfer(5L, 9L, new BigDecimal("300.00"));

        assertEquals(expectedAccount5, account5.getBalance());
        assertEquals(expectedAccount9, account9.getBalance());
    }
    @DisplayName("Проверка deadlock")
    @Test
    void transfer_locksAccountsInAscendingIdOrder(){
        AccountRepository accountRepository = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepository);
        InOrder inOrder = Mockito.inOrder(accountRepository);

        BigDecimal amount1 = new BigDecimal("1000.00");
        BigDecimal amount2 = new BigDecimal("500.00");

        Account account5 = new Account();
        account5.setBalance(amount1);
        account5.setId(5L);

        Account account9 = new Account();
        account9.setBalance(amount2);
        account9.setId(9L);

        when(accountRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(account5));
        when(accountRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(account9));

        accountService.transfer(9L, 5L, new BigDecimal("300.00"));

        inOrder.verify(accountRepository).findByIdForUpdate(5L);
        inOrder.verify(accountRepository).findByIdForUpdate(9L);




    }

    @DisplayName("Проверка на пополнение отрицательной суммы")
    @Test
    void deposit_throwsWhenAmountNotPositive() {
        AccountService accountService = new AccountService(Mockito.mock(AccountRepository.class));


        assertThrows(IllegalArgumentException.class, () -> {
            accountService.deposit(5L, new BigDecimal("-100"));
        });
    }

    @DisplayName("Пополнение на не существующий аккаунт")
    @Test
    void deposit_throwsWhenAccountNotFound() {
        AccountRepository accountRepository = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepository);


        when(accountRepository.findByIdForUpdate(5L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> {
            accountService.deposit(5L, new BigDecimal("100.00"));
        });
    }

    @DisplayName("Удачное пополнение")
    @Test
    void deposit_Successful(){
        AccountRepository accountRepository = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepository);
        Account account = new Account();
        account.setId(5L);
        account.setBalance(new BigDecimal("100.00"));

        when(accountRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(account));

        accountService.deposit(5L,new BigDecimal("200.00"));

        assertEquals(new BigDecimal("300.00"), account.getBalance());
    }

    @DisplayName("Выбрасывания исключение при нехватке денег")
    @Test
    void withdraw_throwsWhenDontEnoughMoney() {
        AccountRepository accountRepository = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepository);

        Account account = new Account();
        account.setBalance(new BigDecimal("100.00"));
        account.setId(5L);

        when(accountRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(account));

        assertThrows(NotEnoughException.class, () -> {
            accountService.withdraw(5L, new BigDecimal("500"));
        });
    }

    @DisplayName("Удачное снятие денег")
    @Test
    void withdraw_Successful() {
        AccountRepository accountRepository = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepository);

        BigDecimal excepted = new BigDecimal("200.00");
        Account account = new Account();
        account.setBalance(new BigDecimal("500.00"));
        account.setId(5L);

        when(accountRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(account));
        accountService.withdraw(5L, new BigDecimal("300.00"));

        assertEquals(excepted, account.getBalance());
    }
    @DisplayName("Снятие всего")
    @Test
    void withdraw_Full(){
        AccountRepository accountRepository = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepository);
        Account account = new Account();
        account.setBalance(new BigDecimal("200.00"));
        account.setId(5L);

        when(accountRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(account));

        accountService.withdraw(5L, new BigDecimal("200.00"));

        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }
    @DisplayName("Вывод баланса")
    @Test
    void getBalance_Successful(){
        AccountRepository accountRepository = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepository);
        Account account = new Account();
        account.setId(5L);
        account.setBalance(new BigDecimal("200.00"));

        when(accountRepository.findById(5L)).thenReturn(Optional.of(account));


        assertEquals(new BigDecimal("200.00"), accountService.getBalance(5L));
    }
    @DisplayName("Счет не найден")
    @Test
    void getBalance_NotFound(){
        AccountRepository accountRepository = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepository);


        when(accountRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> {accountService.getBalance(5L);});

    }
}
