package com.anjali.finance.money_manager.controller;

import com.anjali.finance.money_manager.dto.ProfileDTO;
import com.anjali.finance.money_manager.service.ProfileService;
import com.anjali.finance.money_manager.util.ApiResponse;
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
    public ResponseEntity<ApiResponse<ProfileDTO>> register(@RequestBody ProfileDTO profileDTO){

        ProfileDTO profileDTOSaved = profileService.registerProfile(profileDTO);
        return ResponseEntity.status(HttpStatus.CREATED).
                body(new ApiResponse<>(true,"Profile Created",profileDTOSaved));

    }


}
