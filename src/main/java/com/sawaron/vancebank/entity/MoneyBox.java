    package com.sawaron.vancebank.entity;

    import jakarta.persistence.*;
    import lombok.*;

    import java.math.BigDecimal;


    @Entity
    @Table(name = "moneybox")
    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public class MoneyBox {

        @Id
        @Column(name = "moneybox_id")
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "account_id",nullable = false)
        private Account account;

        @Column(name = "name",nullable = false)
        private String name;

        @Column(name = "description")
        private String description;

        @Column(name = "goal",nullable = false, precision = 19,scale = 2)
        private BigDecimal goal;

        @Column(name = "balance",nullable = false, precision = 19,scale = 2)
        private BigDecimal balance = BigDecimal.ZERO;


        public MoneyBox(Long moneyBoxId, Long accountId, String name, BigDecimal goal, String description, BigDecimal startBalance) {
        }

    }
