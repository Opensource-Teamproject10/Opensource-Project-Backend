package com.example.restaurant.controller;

import com.example.restaurant.entity.UserRank;
import java.util.List;

public class RankUtil {

    public static UserRank getRankByXp(int xp, List<UserRank> ranks) {
        return ranks.stream()
                .filter(r -> xp >= r.getMinXp() && xp <= r.getMaxXp())
                .findFirst()
                .orElse(null);
    }
}
