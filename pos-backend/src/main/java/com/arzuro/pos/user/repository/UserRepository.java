package com.arzuro.pos.user.repository;

import com.arzuro.pos.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
        boolean existsByEmail(String email);
        boolean existsByPhoneNumber(String phoneNumber);
        Optional<User> findByUserName(String userName);
}
