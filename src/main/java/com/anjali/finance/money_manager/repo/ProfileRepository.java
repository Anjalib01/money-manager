package com.anjali.finance.money_manager.repo;

import com.anjali.finance.money_manager.entity.ProfileEntity;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfileRepository extends JpaRepository <ProfileEntity, Long>{

    Optional<ProfileEntity> findByEmail(String email);

    Optional<ProfileEntity> findByActivationToken(String activationToken);

    Page<ProfileEntity> findByIsActiveTrue(Pageable pageable);

}
