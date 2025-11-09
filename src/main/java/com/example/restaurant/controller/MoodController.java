package com.example.restaurant.controller;

import com.example.restaurant.entity.Mood;
import com.example.restaurant.repository.MoodRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class MoodController {

    private final MoodRepository moodRepository;

    public MoodController(MoodRepository moodRepository) {
        this.moodRepository = moodRepository;
    }

    // ✅ 1) 지역 먼저 저장
    @PostMapping("/location")
    public String saveLocation(@RequestBody Mood request) {
        Mood mood = new Mood();
        mood.setLocation(request.getLocation());
        moodRepository.save(mood);
        return "✅ 위치 저장됨";
    }

    // ✅ 2) 기분 + 음식 + location 저장 (둘 다 있을 때만 React에서 호출됨)
    @PostMapping("/mood")
    public Mood saveMood(@RequestBody Mood request) {
        return moodRepository.save(request);
    }
}
