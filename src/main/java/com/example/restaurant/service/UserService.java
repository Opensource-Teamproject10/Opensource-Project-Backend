package com.example.restaurant.service;

import com.example.restaurant.dto.*;
import com.example.restaurant.entity.User;
import com.example.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponseDto register(UserRegisterDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("이미 등록된 이메일입니다.");
        }

        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(dto.getPassword()) // 실제 환경에서는 반드시 암호화 필요
                .build();

        userRepository.save(user);
        return toResponse(user);
    }

    public UserResponseDto updateProfile(UserProfileDto dto) {
        User user = userRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRegion(dto.getRegion());
        user.setPricePreference(dto.getPricePreference());
        user.setFavoriteFoodCategories(dto.getFavoriteFoodCategories());
        userRepository.save(user);
        return toResponse(user);
    }

    public UserResponseDto updateMood(Long id, String mood, String foodType) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setMood(mood);
        user.setLastFoodType(foodType);
        userRepository.save(user);
        return toResponse(user);
    }

    public UserResponseDto getUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return toResponse(user);
    }

    private UserResponseDto toResponse(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .region(user.getRegion())
                .pricePreference(user.getPricePreference())
                .favoriteFoodCategories(user.getFavoriteFoodCategories())
                .mood(user.getMood())
                .lastFoodType(user.getLastFoodType())
                .build();
    }
}
