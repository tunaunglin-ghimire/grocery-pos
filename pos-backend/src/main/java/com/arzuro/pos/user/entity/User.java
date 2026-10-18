package com.arzuro.pos.user.entity;

import com.arzuro.pos.common.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = "id"
                ),
                @UniqueConstraint(
                        columnNames = "email"
                )
                ,
                @UniqueConstraint(
                        columnNames = "phoneNumber"
                )
                ,
                @UniqueConstraint(
                        columnNames = "userName"
                )
        }
)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(
            nullable = false,
            length = 50
    )
    private String name;

    @Column(
            nullable = false,
            length = 50
    )
    private String email;

    @Column(
            nullable = false,
            length = 11
    )
    private String phoneNumber;

    @Column(
            nullable = false,
            length = 50
    )
    private String userName;

    @Column(
            nullable = false,
            length = 500
    )
    private String password;

    @Column(
            nullable = false,
            length = 15
    )
    private Role role;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        createAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void OnUpdate(){updatedAt = LocalDateTime.now();}

}
