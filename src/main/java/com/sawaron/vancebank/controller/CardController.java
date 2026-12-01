package com.sawaron.vancebank.controller;

import com.sawaron.vancebank.entity.Card;
import com.sawaron.vancebank.service.CardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
public class CardController {
    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping
    public ResponseEntity<Void> addCard(@RequestBody Long accountId) {
        cardService.createCard(accountId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    @GetMapping
    public ResponseEntity<List<Card>> getAllCards() {
        return ResponseEntity.ok(cardService.findAll());
    }
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<Card>> getAllCardsByAccountId(@PathVariable Long accountId) {
        return ResponseEntity.ok(cardService.findAllByAccountId(accountId));
    }
}