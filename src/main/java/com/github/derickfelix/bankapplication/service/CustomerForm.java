package com.github.derickfelix.bankapplication.service;

import com.github.derickfelix.bankapplication.model.AccountType;

public record CustomerForm(Long id, String name, String address, String accountNumber,
                           AccountType accountType, String password) {
}
