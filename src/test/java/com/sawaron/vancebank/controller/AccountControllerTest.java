package com.sawaron.vancebank.controller;


import com.sawaron.vancebank.exception.NotEnoughException;
import com.sawaron.vancebank.exception.NotFoundException;
import com.sawaron.vancebank.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;


import java.math.BigDecimal;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest(AccountController.class)
public class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Test
    void getBalance_returns404WhenAccountNotFound() throws Exception {
        when(accountService.getBalance(55L))
                .thenThrow(new NotFoundException("Account Not Found"));

        mockMvc.perform(get("/api/accounts/55/balance"))
                .andExpect(status().isNotFound());
    }

    @Test
    void transfer_returns422WhenNotEnough() throws Exception {
        BigDecimal amount = new BigDecimal("1200.00");
        doThrow(new NotEnoughException("Not Enough"))
                .when(accountService).transfer(5L, 9L, amount);

        mockMvc.perform(post("/api/accounts/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromId\": 5, \"toId\": 9, \"amount\": 1200.00}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("Not Enough"));
    }

}
