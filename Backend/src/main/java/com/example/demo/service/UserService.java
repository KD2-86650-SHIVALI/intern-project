package com.example.demo.service;

import com.example.demo.dto.request.RatingRequest;
import com.example.demo.dto.response.StoreResponse;
import com.example.demo.entity.Rating;
import com.example.demo.entity.Store;
import com.example.demo.entity.User;
import com.example.demo.repository.RatingRepository;
import com.example.demo.repository.StoreRepository;
import com.example.demo.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final StoreRepository storeRepository;
    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;

    public List<StoreResponse> getStores(String search, String sortBy, String sortDir, String email) {
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Specification<Store> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (search != null && !search.isEmpty()) {
                Predicate byName = cb.like(cb.lower(root.get("name")), "%" + search.toLowerCase() + "%");
                Predicate byAddress = cb.like(cb.lower(root.get("address")), "%" + search.toLowerCase() + "%");
                predicates.add(cb.or(byName, byAddress));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = sortDir != null && sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy != null ? sortBy : "name").descending()
                : Sort.by(sortBy != null ? sortBy : "name").ascending();

        return storeRepository.findAll(spec, sort)
                .stream()
                .map(store -> {
                    StoreResponse r = StoreResponse.from(store);
                    Double avg = ratingRepository.findAverageRatingByStore(store);
                    r.setAverageRating(avg != null ? avg : 0.0);
                    Optional<Rating> userRating = ratingRepository.findByUserAndStore(currentUser, store);
                    userRating.ifPresent(rating -> r.setUserRating(rating.getRating()));
                    return r;
                })
                .collect(Collectors.toList());
    }

    public void submitOrUpdateRating(RatingRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Store store = storeRepository.findById(request.getStoreId())
                .orElseThrow(() -> new RuntimeException("Store not found"));

        Optional<Rating> existing = ratingRepository.findByUserAndStore(user, store);
        if (existing.isPresent()) {
            Rating rating = existing.get();
            rating.setRating(request.getRating());
            ratingRepository.save(rating);
        } else {
            Rating rating = Rating.builder()
                    .user(user)
                    .store(store)
                    .rating(request.getRating())
                    .build();
            ratingRepository.save(rating);
        }
    }
}