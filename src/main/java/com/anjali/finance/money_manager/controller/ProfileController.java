package com.anjali.finance.money_manager.controller;

import com.anjali.finance.money_manager.dto.LoginRequestDTO;
import com.anjali.finance.money_manager.dto.LoginResponseDTO;
import com.anjali.finance.money_manager.dto.ProfileDTO;
import com.anjali.finance.money_manager.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/profile")
@RestController
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/register")
    public ResponseEntity<ProfileDTO> register(@RequestBody ProfileDTO profileDTO){

        ProfileDTO profileDTOSaved = profileService.registerProfile(profileDTO);
        return ResponseEntity.status(HttpStatus.CREATED).
                body(profileDTOSaved);

    }


    @GetMapping("/activate")
    public ResponseEntity<String> activateProfile(@RequestParam String token){

        boolean isActivated = profileService.activateProfile(token);

        if(isActivated){
            return ResponseEntity.status(HttpStatus.OK).
                    body("Profile Activated Successfully");
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Activation Token not found");
        }

    }

    @GetMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequestDTO){
        LoginResponseDTO loginResponseDTO = profileService.login(loginRequestDTO);
        return ResponseEntity.status(HttpStatus.OK)
                .body(loginResponseDTO);

    }


}
