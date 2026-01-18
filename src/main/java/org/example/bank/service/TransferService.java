package org.example.bank.service;

import lombok.RequiredArgsConstructor;
import org.example.bank.dto.transfer.*;
import org.example.bank.entity.*;
import org.example.bank.exception.BadRequestException;
import org.example.bank.exception.NotFoundException;
import org.example.bank.repository.AccountRepository;
import org.example.bank.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;

    @Transactional
    public TransferResponse transfer(TransferRequest req) {
        if (req.fromId().equals(req.toId())) {
            throw new BadRequestException("fromId and toId must be different");
        }

        BigDecimal amount = req.amount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount must be > 0");
        }

        UUID first = req.fromId().compareTo(req.toId()) < 0 ? req.fromId() : req.toId();
        UUID second = first.equals(req.fromId()) ? req.toId() : req.fromId();

        Account a1 = accountRepository.findByIdForUpdate(first)
                .orElseThrow(() -> new NotFoundException("Account not found: " + first));
        Account a2 = accountRepository.findByIdForUpdate(second)
                .orElseThrow(() -> new NotFoundException("Account not found: " + second));

        Account from = req.fromId().equals(a1.getId()) ? a1 : a2;
        Account to = req.toId().equals(a1.getId()) ? a1 : a2;

        if (!from.getCurrency().equalsIgnoreCase(to.getCurrency())) {
            throw new BadRequestException("Currencies must match");
        }

        if (from.getBalance().compareTo(amount) < 0) {
            Transfer failed = transferRepository.save(Transfer.builder()
                    .fromAccountId(req.fromId())
                    .toAccountId(req.toId())
                    .amount(amount)
                    .status(TransferStatus.FAILED)
                    .comment(req.comment())
                    .build());
            return toResponse(failed);
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        Transfer ok = transferRepository.save(Transfer.builder()
                .fromAccountId(req.fromId())
                .toAccountId(req.toId())
                .amount(amount)
                .status(TransferStatus.SUCCESS)
                .comment(req.comment())
                .build());

        return toResponse(ok);
    }

    @Transactional(readOnly = true)
    public List<TransferResponse> list(UUID accountId) {
        if (accountId == null) {
            return transferRepository.findAll().stream().map(this::toResponse).toList();
        }
        return transferRepository.findAllByFromAccountIdOrToAccountId(accountId, accountId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public TransferResponse transferByNumber(TransferByNumberRequest req) {
        String fromNo = req.fromNo().trim();
        String toNo = req.toNo().trim();

        if (fromNo.equalsIgnoreCase(toNo)) {
            throw new BadRequestException("fromNo and toNo must be different");
        }

        Account fromAcc = accountRepository.findByAccountNo(fromNo)
                .orElseThrow(() -> new NotFoundException("Account not found: " + fromNo));

        Account toAcc = accountRepository.findByAccountNo(toNo)
                .orElseThrow(() -> new NotFoundException("Account not found: " + toNo));

        // Дальше просто вызываем уже существующую логику по UUID
        return transfer(new TransferRequest(fromAcc.getId(), toAcc.getId(), req.amount(), req.comment()));
    }


    private TransferResponse toResponse(Transfer t) {
        return new TransferResponse(
                t.getId(),
                t.getFromAccountId(),
                t.getToAccountId(),
                t.getAmount(),
                t.getStatus(),
                t.getComment(),
                t.getCreatedAt()
        );
    }

}