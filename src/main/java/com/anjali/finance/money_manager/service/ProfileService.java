package com.anjali.finance.money_manager.service;

import com.anjali.finance.money_manager.dto.ProfileDTO;
import com.anjali.finance.money_manager.entity.ProfileEntity;
import com.anjali.finance.money_manager.repo.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;

    private final ModelMapper modelMapper;

    public ProfileDTO registerProfile(ProfileDTO profileDTO){
        ProfileEntity profileEntity = modelMapper.map(profileDTO, ProfileEntity.class);
        profileEntity.setActivationToken(UUID.randomUUID().toString());

        profileEntity = profileRepository.save(profileEntity);

        profileDTO = modelMapper.map(profileEntity, ProfileDTO.class);
        return  profileDTO;

    }


}
