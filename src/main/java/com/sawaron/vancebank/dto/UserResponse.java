package com.sawaron.vancebank.dto;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email

) { }
