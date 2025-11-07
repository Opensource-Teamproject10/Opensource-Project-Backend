package com.example.restaurant.controller;

import com.example.restaurant.dto.UserProfileDto;
import com.example.restaurant.dto.UserRegisterDto;
import com.example.restaurant.dto.UserResponseDto;
import com.example.restaurant.entity.User;
import com.example.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserRepository userRepository;

    // ✅ 1. 회원가입
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserRegisterDto dto) {
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("이미 가입된 이메일입니다.");
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());

        User saved = userRepository.save(user);
        return ResponseEntity.ok(new UserResponseDto(
                saved.getId(), saved.getName(), saved.getEmail(), saved.getMood(), saved.getFoodType()
        ));
    }

    // ✅ 2. 프로필 업데이트 (기분 + 음식)
    @PostMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody UserProfileDto dto) {
        Optional<User> optionalUser = userRepository.findById(dto.getId());
        if (optionalUser.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = optionalUser.get();
        user.setMood(dto.getMood());
        user.setFoodType(dto.getFoodType());

        User updated = userRepository.save(user);
        return ResponseEntity.ok(new UserResponseDto(
                updated.getId(), updated.getName(), updated.getEmail(), updated.getMood(), updated.getFoodType()
        ));
    }

    // ✅ 3. 사용자 단일 조회
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUser(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(user -> ResponseEntity.ok(new UserResponseDto(
                        user.getId(), user.getName(), user.getEmail(), user.getMood(), user.getFoodType()
                )))
                .orElse(ResponseEntity.notFound().build());
    }
}
