package com.naimur.authenticator.repository;

import com.naimur.authenticator.model.TotpAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TotpAccountRepository extends JpaRepository<TotpAccount, Long> {
    List<TotpAccount> findAllByChatId(Long chatId);
    List<TotpAccount> findAllByChatIdAndActive(Long chatId, boolean active);
    Optional<TotpAccount> findByChatIdAndAccountNameAndActive(Long chatId, String accountName, boolean active);

    List<TotpAccount> findAllByUserId(Long userId);
    List<TotpAccount> findAllByUserIdAndActive(Long userId, boolean active);
    Optional<TotpAccount> findByUserIdAndAccountNameAndActive(Long userId, String accountName, boolean active);
}
