package com.sawaron.vancebank.repository;

import com.sawaron.vancebank.entity.MoneyBox;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MoneyBoxRepository extends JpaRepository<MoneyBox, Long> {

    Optional<MoneyBox> findByIdAndAccount_Id(Long id, Long accountId);
}
