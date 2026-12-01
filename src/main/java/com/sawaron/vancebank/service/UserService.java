package com.sawaron.vancebank.service;

import com.sawaron.vancebank.dto.UserRequest;
import com.sawaron.vancebank.dto.UserResponse;
import com.sawaron.vancebank.entity.User;
import com.sawaron.vancebank.exception.NotFoundException;
import com.sawaron.vancebank.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;


@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail());
    }

    @Transactional
    public void createUser(UserRequest userRequest) {
        if (userRequest == null) {
            throw new IllegalArgumentException("UserRequest is null");
        }
        if (userRequest.firstName() == null || userRequest.firstName().isBlank()) {
            throw new IllegalArgumentException("UserRequest.firstName is null");
        }
        if (userRequest.lastName() == null || userRequest.lastName().isBlank()) {
            throw new IllegalArgumentException("UserRequest.lastName is null");
        }
        if (userRequest.email() == null || userRequest.email().isBlank()) {
            throw new IllegalArgumentException("UserRequest.email is null");
        }
        if (userRequest.password() == null || userRequest.password().isBlank()) {
            throw new IllegalArgumentException("UserRequest.password is null");
        }
        if (userRepository.existsByEmail(userRequest.email())) {
            throw new IllegalArgumentException("UserRequest email already exists");
        }


        User user = new User();
        user.setFirstName(userRequest.firstName());
        user.setLastName(userRequest.lastName());
        user.setEmail(userRequest.email());
        user.setPassword(userRequest.password());
        userRepository.save(user);

    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));

        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse).toList();
    }

}
