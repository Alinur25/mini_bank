package org.example.bank.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.bank.dto.account.*;
import org.example.bank.service.AccountService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public AccountResponse create(@RequestBody @Valid AccountCreateRequest req) {
        return accountService.create(req);
    }

    @GetMapping("/{id}")
    public AccountResponse get(@PathVariable UUID id) {
        return accountService.get(id);
    }

    @PostMapping("/{accountNo}/deposit")
    public AccountResponse deposit(@PathVariable String accountNo, @RequestBody @Valid BalanceChangeRequest req) {
        return accountService.deposit(accountNo, req);
    }

    @PostMapping("/{accountNo}/withdraw")
    public AccountResponse withdraw(@PathVariable String accountNo, @RequestBody @Valid BalanceChangeRequest req) {
        return accountService.withdraw(accountNo, req);
    }


    @GetMapping
    public List<AccountResponse> list() {
        return accountService.list();
    }

}