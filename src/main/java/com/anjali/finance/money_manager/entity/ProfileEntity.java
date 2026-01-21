package com.anjali.finance.money_manager.entity;

import com.anjali.finance.money_manager.util.CommonUtil;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Table(name = "profile")
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Data
@Getter
@Setter
public class ProfileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    @Column(unique = true)
    private String email;
    private String password;
    private String profileImageUrl;
    private Boolean isActive;
    private String activationToken;
    @Column(updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist(){
        if(CommonUtil.isNull(isActive)){
            isActive = false;
        }
    }
}
