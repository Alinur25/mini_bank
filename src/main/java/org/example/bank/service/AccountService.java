package org.example.bank.service;
import lombok.RequiredArgsConstructor;
import org.example.bank.dto.account.*;
import org.example.bank.entity.Account;
import org.example.bank.exception.BadRequestException;
import org.example.bank.exception.NotFoundException;
import org.example.bank.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    private String generateAccountNo() {
        while (true) {
            int n = (int) (Math.random() * 1_000_000);
            String no = "ACC" + String.format("%06d", n);
            if (!accountRepository.existsByAccountNo(no)) {
                return no;
            }
        }
    }
    @Transactional
    public AccountResponse create(AccountCreateRequest req) {
        Account account = Account.builder()
                .accountNo(generateAccountNo())
                .ownerName(req.ownerName())
                .currency(req.currency())
                .balance(req.initialBalance())
                .build();

        Account saved = accountRepository.save(account);
        return toResponse(saved);
    }


    @Transactional(readOnly = true)
    public AccountResponse get(UUID id) {
        Account a = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Account not found: " + id));
        return toResponse(a);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> list() {
        return accountRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public AccountResponse deposit(String accountNo, BalanceChangeRequest req) {
        Account a = accountRepository.findByAccountNo(accountNo)
                .orElseThrow(() -> new NotFoundException("Account not found: " + accountNo));
        a.setBalance(a.getBalance().add(req.amount()));
        return toResponse(a);
    }

    @Transactional
    public AccountResponse withdraw(String accountNo, BalanceChangeRequest req) {
        Account a = accountRepository.findByAccountNo(accountNo)
                .orElseThrow(() -> new NotFoundException("Account not found: " + accountNo));
        if (a.getBalance().compareTo(req.amount()) < 0) {
            throw new BadRequestException("Insufficient funds");
        }
        a.setBalance(a.getBalance().subtract(req.amount()));
        return toResponse(a);
    }

    private AccountResponse toResponse(Account a) {
        return new AccountResponse(
                a.getId(),
                a.getAccountNo(),
                a.getOwnerName(),
                a.getCurrency(),
                a.getBalance(),
                a.getCreatedAt()
        );
    }
}
