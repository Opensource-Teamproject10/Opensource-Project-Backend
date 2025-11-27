package com.example.restaurant.service;

import com.example.restaurant.dto.UserProfileDto;
import com.example.restaurant.dto.UserRegisterDto;
import com.example.restaurant.dto.UserResponseDto;
import com.example.restaurant.entity.User;
import com.example.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // 회원가입 로직 (DTO -> entity)
    public UserResponseDto register(UserRegisterDto dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("이미 등록된 이메일입니다.");
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setPreferredArea(dto.getPreferredArea());
        user.setPriceRange(dto.getSelectedPriceRange());
        user.setFoodCategories(String.join(",", dto.getSelectedCategories()));

        userRepository.save(user);

        return toResponse(user);
    }

    // 프로필 수정 (mood, foodType)
    public UserResponseDto updateProfile(UserProfileDto dto) {

        User user = userRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setMood(dto.getMood());
        user.setFoodType(dto.getFoodType());

        userRepository.save(user);

        return toResponse(user);
    }

    // 단일 조회
    public UserResponseDto getUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return toResponse(user);
    }

    // entity -> DTO 변환 (UserResponseDto 기준)
    private UserResponseDto toResponse(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .mood(user.getMood())
                .foodType(user.getFoodType())
                .build();
    }
}
