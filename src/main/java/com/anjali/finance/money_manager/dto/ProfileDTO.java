package com.anjali.finance.money_manager.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfileDTO {

    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String profileImageUrl;
    private Boolean isActive;
    private String activationToken;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
