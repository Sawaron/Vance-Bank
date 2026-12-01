package com.sawaron.vancebank.dto;

public record UserRequest(
        String firstName,
        String lastName,
        String email,
        String password
) {}
