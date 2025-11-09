package com.example.restaurant.repository;

import com.example.restaurant.entity.Mood;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MoodRepository extends JpaRepository<Mood, Long> { }
