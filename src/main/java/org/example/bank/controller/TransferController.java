package org.example.bank.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.bank.dto.transfer.*;
import org.example.bank.service.TransferService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    public TransferResponse create(@RequestBody @Valid TransferRequest req) {
        return transferService.transfer(req);
    }

    @GetMapping
    public List<TransferResponse> list(@RequestParam(required = false) UUID accountId) {
        return transferService.list(accountId);
    }

    @PostMapping("/by-number")
    public TransferResponse createByNumber(@RequestBody @Valid TransferByNumberRequest req) {
        return transferService.transferByNumber(req);
    }

}