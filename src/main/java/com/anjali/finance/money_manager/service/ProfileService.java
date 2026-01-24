package com.anjali.finance.money_manager.service;

import com.anjali.finance.money_manager.dto.LoginRequestDTO;
import com.anjali.finance.money_manager.dto.LoginResponseDTO;
import com.anjali.finance.money_manager.dto.ProfileDTO;
import com.anjali.finance.money_manager.entity.ProfileEntity;
import com.anjali.finance.money_manager.event.model.UserRegisteredEvent;
import com.anjali.finance.money_manager.repo.ProfileRepository;
import com.anjali.finance.money_manager.security.JwtService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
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

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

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

    public LoginResponseDTO login(LoginRequestDTO request) {

        String validationError = checkProfileExistAndIsActive(request.getEmail());
        if (validationError != null) {
            return new LoginResponseDTO(null, validationError);
        }

        return authenticateUser(request.getEmail(), request.getPassword());
    }

    @Transactional
    private String checkProfileExistAndIsActive(String email) {
        ProfileEntity profile = profileRepository.findByEmail(email)
                .orElse(null);

        if (profile == null) {
            log.warn("Login attempt for non-registered email={}", email);
            return "User not registered";
        }

        if (!profile.getIsActive()) {
            log.warn("Login attempt for inactive account email={}", email);

            if (profile.getActivationToken() == null) {
                profile.setActivationToken(UUID.randomUUID().toString());
                profileRepository.save(profile);
            }

            eventPublisher.publishEvent(new UserRegisteredEvent(profile));

            return "Account not activated. A new activation email has been sent.";
        }

        return null;
    }

    private LoginResponseDTO authenticateUser(String email, String password) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
        } catch (Exception ex) {
            log.error("Exception encountered",ex);
            log.warn("Invalid password attempt email={}", email);
            return new LoginResponseDTO(null, "Invalid password");
        }

        String token = jwtService.generateToken(email);
        log.info("User logged in successfully email={}", email);
        return new LoginResponseDTO(token, "Login successful");
    }

    public ProfileEntity getCurrentProfile(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return profileRepository.findByEmail(authentication.getName())
                .orElseThrow(()->new UsernameNotFoundException("Profile not found with email: "+ authentication.getName()));
    }


}
