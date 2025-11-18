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
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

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
        
        // --- 1. (수정) save()가 반환하는 객체를 받습니다. ---
        // 'user' 객체가 아닌, DB에 저장된 후 ID가 보장된 'savedUser'를 받아야 합니다.
        User savedUser = userRepository.save(user);

        // --- 2. (수정) 'savedUser'의 ID를 확인합니다. ---
        if (savedUser.getId() == null) {
            return ResponseEntity.status(500).body("데이터베이스 저장 후 ID를 반환받지 못했습니다.");
        }
        if (savedUser.getEmail() == null) {
            return ResponseEntity.status(500).body("데이터베이스 저장 후 이메일이 null입니다.");
        }
        // ---

        // 3. (수정) 'user'가 아닌 'savedUser'의 정보로 토큰 생성
        String token = JWTUtil.createJwt(savedUser.getEmail(), savedUser.getId());
        
        return ResponseEntity.ok(Map.of("token", token));
    }

    // ... (login, updateProfile, getMyUser 메서드는 변경 없음) ...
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

    /**
     * ✅ 3. 프로필 업데이트 (기분 + 음식) (인증 필요)
     */
    @PostMapping("/profile")
    public ResponseEntity<?> updateProfile(
           @RequestHeader("Authorization") String authHeader, 
           @RequestBody UserProfileDto dto) 
        {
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
                updated.getId(), updated.getName(), updated.getEmail(), updated.getMood(), updated.getFoodType()
        ));
    }

    /**
     * ✅ 4. "내 정보" 조회 (인증 필요)
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> getMyUser(@RequestHeader("Authorization") String authHeader) {
        Long userId;
        try {
            userId = JWTUtil.getUserIdFromToken(authHeader);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(null);
        }
        
        return userRepository.findById(userId)
                .map(user -> ResponseEntity.ok(new UserResponseDto(
                        user.getId(), user.getName(), user.getEmail(), user.getMood(), user.getFoodType()
                )))
                .orElse(ResponseEntity.status(404).build());
    }
}
    // // ✅ 3. 사용자 단일 조회
    // @GetMapping("/{id}")
    // public ResponseEntity<UserResponseDto> getUser(@PathVariable Long id) {
    //     return userRepository.findById(id)
    //             .map(user -> ResponseEntity.ok(new UserResponseDto(
    //                     user.getId(), user.getName(), user.getEmail(), user.getMood(), user.getFoodType()
    //             )))
    //             .orElse(ResponseEntity.notFound().build());
    // }

