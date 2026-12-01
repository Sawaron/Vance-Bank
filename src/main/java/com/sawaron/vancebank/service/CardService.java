package com.sawaron.vancebank.service;

import com.sawaron.vancebank.entity.Account;
import com.sawaron.vancebank.entity.Card;
import com.sawaron.vancebank.enums.CardStatus;
import com.sawaron.vancebank.exception.NotFoundException;
import com.sawaron.vancebank.repository.AccountRepository;
import com.sawaron.vancebank.repository.CardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;


@Service
public class CardService {
    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    private static final SecureRandom RANDOM = new SecureRandom();

    public CardService(CardRepository cardRepository, AccountRepository accountRepository) {
        this.cardRepository = cardRepository;
        this.accountRepository = accountRepository;
    }

    private String generateCardNumber() {
        String candidate;
        do {
            StringBuilder sb = new StringBuilder("4276");
            while (sb.length() < 15) {
                sb.append(RANDOM.nextInt(10));
            }
            sb.append(calculateLuhnCheckDigit(sb.toString()));
            candidate = sb.toString();
        } while (cardRepository.existsByCardNumber(candidate));
        return candidate;
    }

    private int calculateLuhnCheckDigit(String first15Digits) {
        int sum = 0;
        boolean shouldDouble = true;

        for (int i = first15Digits.length() - 1; i >= 0; i--) {
            int digit = first15Digits.charAt(i) - '0';
            if (shouldDouble) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            shouldDouble = !shouldDouble;
        }
        return (10 - (sum % 10)) % 10;
    }
    @Transactional(readOnly = true)
    public List<Card> findAll()  {
        return cardRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Card findById(Long id) {
        if (id == null) {
            throw new NotFoundException("Card id is null");
        }
        return cardRepository.findById(id).orElseThrow(() -> new NotFoundException("Card not found"));
    }
    @Transactional
    public void createCard(Long accountId){
        if(accountId == null){
            throw new IllegalArgumentException("Account id is null");
        }
        Account account = accountRepository.findById(accountId).orElseThrow(() -> new NotFoundException("Account not found"));
        Card card = new Card();
        card.setAccount(account);
        card.setCardNumber(this.generateCardNumber());
        card.setExpiryDate(LocalDate.now().plusYears(3));
        card.setCvv(String.format("%03d", RANDOM.nextInt(1000)));
        card.setStatus(CardStatus.ACTIVE);
        cardRepository.save(card);
    }
    @Transactional(readOnly = true)
    public List<Card> findAllByAccountId(Long accountId) {
        if (accountId == null) {
            throw new IllegalArgumentException("Account id is null");
        }
        if (!accountRepository.existsById(accountId)) {
            throw new NotFoundException("Account not found");
        }
       return cardRepository.findAllByAccount_Id(accountId);

    }


}
