package com.naimur.authenticator.controller;

import com.naimur.authenticator.dto.AddAccountRequest;
import com.naimur.authenticator.dto.TotpCodeResponse;
import com.naimur.authenticator.model.TotpAccount;
import com.naimur.authenticator.repository.TotpAccountRepository;
import com.naimur.authenticator.service.EncryptionService;
import com.naimur.authenticator.service.TotpGenerator;
import com.naimur.authenticator.dto.AccountResponse;
import com.naimur.authenticator.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/totp")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:5173"})
public class TotpController {

    private final TotpAccountRepository accountRepository;

    private final EncryptionService encryptionService;

    public TotpController(TotpAccountRepository accountRepository, EncryptionService encryptionService) {
        this.accountRepository = accountRepository;
        this.encryptionService = encryptionService;
    }

    @PostMapping("/accounts")
    public ResponseEntity<?> addAccount(@Valid @RequestBody AddAccountRequest request,
                                        HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");

        // Check if account exists
        if (accountRepository.findByUserIdAndAccountNameAndActive(
                userId, request.getAccountName().toLowerCase(), true).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, "Account already exists"));
        }

        try {
            // Validate TOTP secret
            TotpGenerator.generate(request.getTotpSecret());

            String encrypted = encryptionService.encrypt(request.getTotpSecret());
            TotpAccount account = TotpAccount.forWebUser(userId,
                    request.getAccountName().toLowerCase(), encrypted);
            accountRepository.save(account);

            return ResponseEntity.ok(new ApiResponse(true, "Account added successfully",
                    new AccountResponse(account.getId(), account.getAccountName())));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, "Invalid TOTP secret"));
        }
    }

    @GetMapping("/accounts")
    public ResponseEntity<?> listAccounts(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");

        List<AccountResponse> accounts = accountRepository.findAllByUserIdAndActive(userId, true)
                .stream()
                .map(acc -> new AccountResponse(acc.getId(), acc.getAccountName()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ApiResponse(true, "Accounts retrieved", accounts));
    }

    @GetMapping("/accounts/{accountName}/code")
    public ResponseEntity<?> getCode(@PathVariable String accountName,
                                     HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");

        return accountRepository.findByUserIdAndAccountNameAndActive(
                        userId, accountName.toLowerCase(), true)
                .map(account -> {
                    String secret = encryptionService.decrypt(account.getEncryptedSecret());
                    String code = TotpGenerator.generate(secret);
                    int validFor = TotpGenerator.getRemainingSeconds();

                    return ResponseEntity.ok(new ApiResponse(true, "Code generated",
                            new TotpCodeResponse(account.getAccountName(), code, validFor)));
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse(false, "Account not found")));
    }

    @DeleteMapping("/accounts/{accountName}")
    public ResponseEntity<?> deleteAccount(@PathVariable String accountName,
                                           HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");

        return accountRepository.findByUserIdAndAccountNameAndActive(
                        userId, accountName.toLowerCase(), true)
                .map(account -> {
                    account.setActive(false);
                    accountRepository.save(account);
                    return ResponseEntity.ok(new ApiResponse(true, "Account deleted successfully"));
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse(false, "Account not found")));
    }
}
