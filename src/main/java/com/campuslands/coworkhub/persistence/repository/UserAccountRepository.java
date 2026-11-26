package com.campuslands.coworkhub.persistence.repository;

import com.campuslands.coworkhub.persistence.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    //Optional obliga a tratar el caso de que no exista
    Optional<UserAccount> findByUsername(String username);

    boolean existsByUsernameIgnoreCase(String username);
}
