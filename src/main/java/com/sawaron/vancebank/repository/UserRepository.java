package com.sawaron.vancebank.repository;

import com.sawaron.vancebank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {
     boolean existsByEmail(String email);
}
