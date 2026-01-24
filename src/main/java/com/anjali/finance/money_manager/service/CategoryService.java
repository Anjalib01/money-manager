package com.anjali.finance.money_manager.service;

import com.anjali.finance.money_manager.dto.CategoryDTO;
import com.anjali.finance.money_manager.entity.Category;
import com.anjali.finance.money_manager.entity.ProfileEntity;
import com.anjali.finance.money_manager.repo.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final ProfileService profileService;
    private final CategoryRepository categoryRepository;

    public CategoryDTO saveCategory(CategoryDTO categoryDTO){
        ProfileEntity currentProfile = profileService.getCurrentProfile();

        if(categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), currentProfile.getId())){
            throw new RuntimeException("Category with name already exists");
        }

        Category category = toEntity(categoryDTO, currentProfile);
        Category savedCategory = categoryRepository.save(category);

        log.info("Category created: name={}, profileId={}", savedCategory.getName(), currentProfile.getId());

        return toDTO(category);

    }

    private Category toEntity(CategoryDTO categoryDTO, ProfileEntity profile){
        return Category.builder()
                .name(categoryDTO.getName())
                .icon(categoryDTO.getIcon())
                .profile(profile)
                .type(categoryDTO.getType())
                .build();
    }


    private CategoryDTO toDTO(Category entity){
        return CategoryDTO.builder()
                .id(entity.getId())
                .profileId(entity.getId())
                .name(entity.getName())
                .icon(entity.getIcon())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .type(entity.getType())
                .build();
    }

    public List<CategoryDTO> getCategoriesForCurrentUser(){
        ProfileEntity profile = profileService.getCurrentProfile();

        log.debug("Fetching categories for profileId={}", profile.getId());

        return categoryRepository.findByProfileId(profile.getId())
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public List<CategoryDTO> getCategoriesByTypeForCurrentUser(String type){
        ProfileEntity profile = profileService.getCurrentProfile();

        log.debug("Fetching categories by type={} for profileId={}", type, profile.getId());

        return categoryRepository.findByTypeAndProfileId(type, profile.getId())
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public CategoryDTO updateCategory(Long categoryId, CategoryDTO categoryDTO){
        ProfileEntity profile = profileService.getCurrentProfile();

        Category existingCategory = categoryRepository.findByIdAndProfileId(categoryId, profile.getId()).
                orElseThrow(()-> new RuntimeException("Category not found"));

        existingCategory.setName(categoryDTO.getName());
        existingCategory.setIcon(categoryDTO.getIcon());
        existingCategory = categoryRepository.save(existingCategory);

        log.info("Category updated: id={}, profileId={}", categoryId, profile.getId());

        return toDTO(existingCategory);
    }
}
