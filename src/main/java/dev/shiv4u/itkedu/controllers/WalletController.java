package dev.shiv4u.itkedu.controllers;

import dev.shiv4u.itkedu.dtos.WalletRequestDto;
import dev.shiv4u.itkedu.dtos.WalletResponseDto;
import dev.shiv4u.itkedu.exceptions.InsufficientBalanceException;
import dev.shiv4u.itkedu.exceptions.InvalidAmountException;
import dev.shiv4u.itkedu.exceptions.WalletNotFoundException;
import dev.shiv4u.itkedu.models.Wallet;
import dev.shiv4u.itkedu.services.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/wallet")
public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }
    @PostMapping
    public ResponseEntity<WalletResponseDto> createWallet(@RequestBody WalletRequestDto walletRequestDtoDto) throws WalletNotFoundException,
            InvalidAmountException, InsufficientBalanceException {
        return ResponseEntity.ok(walletService.depositOrWithdrawFunds(walletRequestDtoDto));
    }
    @GetMapping("/{id}")
    public ResponseEntity<WalletResponseDto> getWallet(@PathVariable UUID id) throws WalletNotFoundException {
        return ResponseEntity.ok(walletService.getUserDetailsById(id));
    }
}
