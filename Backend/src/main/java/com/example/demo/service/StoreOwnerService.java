package com.example.demo.service;

import com.example.demo.dto.response.UserResponse;
import com.example.demo.entity.Rating;
import com.example.demo.entity.Store;
import com.example.demo.entity.User;
import com.example.demo.repository.RatingRepository;
import com.example.demo.repository.StoreRepository;
import com.example.demo.repository.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StoreOwnerService {

    private final StoreRepository storeRepository;
    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;

    public OwnerDashboard getDashboard(String email) {
        User owner = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Owner not found"));
        Store store = storeRepository.findByOwner(owner)
                .orElseThrow(() -> new RuntimeException("Store not found for this owner"));

        Double avg = ratingRepository.findAverageRatingByStore(store);
        List<Rating> ratings = ratingRepository.findByStore(store);

        List<UserResponse> raters = ratings.stream()
                .map(r -> UserResponse.from(r.getUser()))
                .collect(Collectors.toList());

        return new OwnerDashboard(avg != null ? avg : 0.0, raters);
    }

    @Data
    public static class OwnerDashboard {
        private final Double averageRating;
        private final List<UserResponse> raters;
    }
}