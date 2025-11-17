package com.naimur.authenticator.repository;

import com.naimur.authenticator.model.UserState;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserStateRepository extends JpaRepository<UserState, Long> {
}
