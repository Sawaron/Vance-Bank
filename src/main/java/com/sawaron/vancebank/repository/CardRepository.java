package com.sawaron.vancebank.repository;

import com.sawaron.vancebank.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardRepository extends JpaRepository<Card, Long> {
    boolean existsByCardNumber(String cardNumber);
    List<Card> findAllByAccount_Id(long accountId);

}
