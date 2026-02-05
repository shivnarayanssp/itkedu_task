package dev.shiv4u.itkedu.controllers;

/* ===== JUnit ===== */
import org.junit.jupiter.api.Test;

/* ===== Spring Test ===== */
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/* ===== Jackson ===== */
import com.fasterxml.jackson.databind.ObjectMapper;

/* ===== Mockito ===== */
import org.mockito.Mockito;

/* ===== Static MockMvc imports ===== */
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/* ===== Java ===== */
import java.math.BigDecimal;
import java.util.UUID;

/* ===== Application imports ===== */
import dev.shiv4u.itkedu.services.WalletService;
import dev.shiv4u.itkedu.dtos.WalletRequestDto;
import dev.shiv4u.itkedu.dtos.WalletResponseDto;
import dev.shiv4u.itkedu.exceptions.InvalidAmountException;
import dev.shiv4u.itkedu.exceptions.InsufficientBalanceException;
import dev.shiv4u.itkedu.exceptions.WalletNotFoundException;

@WebMvcTest(WalletController.class)
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WalletService walletService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WalletService walletService;

    @Autowired
    private ObjectMapper objectMapper;

    /* ---------------- POST /wallet ---------------- */

    @Test
    void createWallet_success() throws Exception {
        WalletRequestDto request = new WalletRequestDto(
                UUID.randomUUID(),
                new BigDecimal("500")
        );

        WalletResponseDto response = new WalletResponseDto(
                request.getUserId(),
                new BigDecimal("500")
        );

        Mockito.when(walletService.depositOrWithdrawFunds(Mockito.any()))
                .thenReturn(response);

        mockMvc.perform(post("/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(500));
    }

    @Test
    void createWallet_invalidAmount() throws Exception {
        WalletRequestDto request = new WalletRequestDto(
                UUID.randomUUID(),
                BigDecimal.ZERO
        );

        Mockito.when(walletService.depositOrWithdrawFunds(Mockito.any()))
                .thenThrow(new InvalidAmountException("Invalid amount"));

        mockMvc.perform(post("/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid amount"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void createWallet_insufficientBalance() throws Exception {
        WalletRequestDto request = new WalletRequestDto(
                UUID.randomUUID(),
                new BigDecimal("-100")
        );

        Mockito.when(walletService.depositOrWithdrawFunds(Mockito.any()))
                .thenThrow(new InsufficientBalanceException("Insufficient balance"));

        mockMvc.perform(post("/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insufficient balance"))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createWallet_walletNotFound() throws Exception {
        WalletRequestDto request = new WalletRequestDto(
                UUID.randomUUID(),
                new BigDecimal("100")
        );

        Mockito.when(walletService.depositOrWithdrawFunds(Mockito.any()))
                .thenThrow(new WalletNotFoundException("Wallet not found"));

        mockMvc.perform(post("/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Wallet not found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    /* ---------------- INVALID JSON ---------------- */

    @Test
    void createWallet_invalidJson() throws Exception {
        String invalidJson = "{ \"userId\": \"abc\", \"amount\": }"; // broken JSON

        mockMvc.perform(post("/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    /* ---------------- GET /wallet/{id} ---------------- */

    @Test
    void getWallet_success() throws Exception {
        UUID walletId = UUID.randomUUID();

        WalletResponseDto response = new WalletResponseDto(
                walletId,
                new BigDecimal("1000")
        );

        Mockito.when(walletService.getUserDetailsById(walletId))
                .thenReturn(response);

        mockMvc.perform(get("/wallet/{id}", walletId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1000));
    }

    @Test
    void getWallet_notFound() throws Exception {
        UUID walletId = UUID.randomUUID();

        Mockito.when(walletService.getUserDetailsById(walletId))
                .thenThrow(new WalletNotFoundException("Wallet not found"));

        mockMvc.perform(get("/wallet/{id}", walletId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Wallet not found"))
                .andExpect(jsonPath("$.status").value(404));
    }
}

