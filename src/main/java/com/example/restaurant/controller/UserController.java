package com.example.restaurant.controller;

import com.example.restaurant.dto.*;
import com.example.restaurant.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    // 회원가입
    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> registerUser(@RequestBody UserRegisterDto dto) {
        return ResponseEntity.ok(userService.register(dto));
    }

    // 프로필 설정
    @PostMapping("/profile")
    public ResponseEntity<UserResponseDto> setProfile(@RequestBody UserProfileDto dto) {
        return ResponseEntity.ok(userService.updateProfile(dto));
    }

    // 프로필 조회
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUser(id));
    }

    // 현재 기분 + 음식 카테고리 선택
    @PostMapping("/{id}/mood")
    public ResponseEntity<UserResponseDto> updateMood(
            @PathVariable Long id,
            @RequestParam String mood,
            @RequestParam String foodType
    ) {
        return ResponseEntity.ok(userService.updateMood(id, mood, foodType));
    }
}
