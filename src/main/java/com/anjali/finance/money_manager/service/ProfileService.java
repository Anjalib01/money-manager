package com.anjali.finance.money_manager.service;

import com.anjali.finance.money_manager.dto.ProfileDTO;
import com.anjali.finance.money_manager.entity.ProfileEntity;
import com.anjali.finance.money_manager.event.model.UserRegisteredEvent;
import com.anjali.finance.money_manager.repo.ProfileRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {

    private final ProfileRepository profileRepository;

    private final ModelMapper modelMapper;

    private final ApplicationEventPublisher eventPublisher;

    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ProfileDTO registerProfile(ProfileDTO profileDTO){

        log.info("User registration started for email={}", profileDTO.getEmail());

        ProfileEntity profileEntity = modelMapper.map(profileDTO, ProfileEntity.class);
        profileEntity.setActivationToken(UUID.randomUUID().toString());
        profileEntity.setPassword(passwordEncoder.encode(profileEntity.getPassword()));
        profileEntity = profileRepository.save(profileEntity);

        log.info("User registered successfully userId={}", profileEntity.getId());

        eventPublisher.publishEvent(new UserRegisteredEvent(profileEntity));

        return modelMapper.map(profileEntity, ProfileDTO.class);
    }

    public boolean activateProfile(String activationToken){
        Optional<ProfileEntity> optionalProfile =
                profileRepository.findByActivationToken(activationToken);

        if (optionalProfile.isEmpty()) {
            log.warn("Activation failed: invalid token");
            return false;
        }

        ProfileEntity profile = optionalProfile.get();

        if (profile.getIsActive()) {
            log.info("Profile already active userId={}", profile.getId());
            return true;
        }

        profile.setIsActive(true);
        profile.setActivationToken(null);

        profileRepository.save(profile);

        log.info("Profile activated successfully userId={}", profile.getId());

        return true;

    }


}
