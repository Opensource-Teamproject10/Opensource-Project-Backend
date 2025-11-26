package com.example.restaurant.controller;

import com.example.restaurant.config.JWTUtil;
import com.example.restaurant.dto.UserLoginDto;
import com.example.restaurant.dto.UserProfileDto;
import com.example.restaurant.dto.UserRegisterDto;
import com.example.restaurant.dto.UserResponseDto;
import com.example.restaurant.entity.User;
import com.example.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/user")  // prefix 유지
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // 회원가입 + 로그인 (토큰 생성)
    @PostMapping("/register")
    public ResponseEntity<?> registerAndLogin(@RequestBody UserRegisterDto dto) {

        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("이미 가입된 이메일입니다.");
        }

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setPreferredArea(dto.getPreferredArea());
        user.setPriceRange(dto.getSelectedPriceRange());
        user.setFoodCategories(String.join(",", dto.getSelectedCategories()));

        User savedUser = userRepository.save(user);

        if (savedUser.getId() == null) {
            return ResponseEntity.status(500).body("데이터베이스 저장 후 ID를 반환받지 못했습니다.");
        }

        String token = JWTUtil.createJwt(savedUser.getEmail(), savedUser.getId());

        return ResponseEntity.ok(Map.of("token", token));
    }

    // 로그인
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserLoginDto dto) {

        Optional<User> optionalUser = userRepository.findByEmail(dto.getEmail());

        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(401).body("이메일 또는 비밀번호가 일치하지 않습니다.");
        }

        User user = optionalUser.get();

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body("이메일 또는 비밀번호가 일치하지 않습니다.");
        }

        String token = JWTUtil.createJwt(user.getEmail(), user.getId());

        return ResponseEntity.ok(Map.of("token", token));
    }

    // 프로필 업데이트
    @PostMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody UserProfileDto dto
    ) {
        Long userId;
        try {
            userId = JWTUtil.getUserIdFromToken(authHeader);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid or expired token");
        }

        Optional<User> optionalUser = userRepository.findById(userId);

        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(404).body("User not found");
        }

        User user = optionalUser.get();

        user.setMood(dto.getMood());
        user.setFoodType(dto.getFoodType());

        User updated = userRepository.save(user);

        return ResponseEntity.ok(new UserResponseDto(
                updated.getId(),
                updated.getName(),
                updated.getEmail(),
                updated.getMood(),
                updated.getFoodType()
        ));
    }

    // 내 정보 조회
    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> getMyUser(
            @RequestHeader("Authorization") String authHeader
    ) {
        Long userId;
        try {
            userId = JWTUtil.getUserIdFromToken(authHeader);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(null);
        }

        return userRepository.findById(userId)
                .map(user -> ResponseEntity.ok(new UserResponseDto(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getMood(),
                        user.getFoodType()
                )))
                .orElse(ResponseEntity.status(404).build());
    }
}
