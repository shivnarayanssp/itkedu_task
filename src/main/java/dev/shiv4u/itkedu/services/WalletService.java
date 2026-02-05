package dev.shiv4u.itkedu.services;

import dev.shiv4u.itkedu.dtos.WalletRequestDto;
import dev.shiv4u.itkedu.dtos.WalletResponseDto;
import dev.shiv4u.itkedu.exceptions.InsufficientBalanceException;
import dev.shiv4u.itkedu.exceptions.InvalidAmountException;
import dev.shiv4u.itkedu.exceptions.WalletNotFoundException;
import dev.shiv4u.itkedu.models.OperationType;
import dev.shiv4u.itkedu.models.Wallet;
import dev.shiv4u.itkedu.repositories.walletRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class WalletService {
    private final walletRepository walletRepository;
    public WalletService(walletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }
    public WalletResponseDto depositOrWithdrawFunds(WalletRequestDto request) throws InvalidAmountException,
            WalletNotFoundException, InsufficientBalanceException {
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero");
        }
        Wallet wallet = walletRepository.findByUserId(request.getUserId());
        if (wallet == null) {
            throw new WalletNotFoundException("Wallet not found");
        }
        OperationType operationType =
                OperationType.valueOf(request.getOperationType());

        if (operationType == OperationType.DEPOSIT) {
            wallet.setAmount(wallet.getAmount().add(request.getAmount()));
        }
        else if (operationType == OperationType.WITHDRAW) {

            if (wallet.getAmount().compareTo(request.getAmount()) < 0) {
                throw new InsufficientBalanceException("Insufficient wallet balance");
            }
            wallet.setAmount(wallet.getAmount().subtract(request.getAmount()));
        }
        else {
            throw new IllegalArgumentException("Invalid operation type");
        }
        Wallet updatedWallet = walletRepository.save(wallet);
        WalletResponseDto response = new WalletResponseDto();
        response.setUserId(updatedWallet.getId());
        response.setAmount(updatedWallet.getAmount());
        response.setOperationType(operationType.name());
        response.setMessage("Transaction successful");
        return response;
    }
    public WalletResponseDto getUserDetailsById(UUID id) throws WalletNotFoundException {
        Wallet wallet = walletRepository.findByUserId(id);
        if(wallet == null) {
            new WalletNotFoundException("Wallet not found for id: " + id);
        }
        WalletResponseDto response = new WalletResponseDto();
        response.setUserId(wallet.getUserId());
        response.setAmount(wallet.getAmount());
        response.setOperationType("FETCH");
        response.setMessage("Wallet details fetched successfully");
        return response;
    }
}
