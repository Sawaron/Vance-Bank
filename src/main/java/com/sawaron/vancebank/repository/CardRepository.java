package com.sawaron.vancebank.repository;

import com.sawaron.vancebank.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardRepository extends JpaRepository<Card, Long> {
    boolean existsByCardNumber(String cardNumber);
    Card findByCardNumber(String cardNumber);
    List<Card> findAllByActiveAndBlocked(boolean active, boolean blocked);
    List<Card> findAllByBlocked(boolean blocked);
    List<Card> findAllByAccount_Id(long accountId);

}
