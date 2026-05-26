package com.example.demo.service;

import com.example.demo.dto.request.CreateStoreRequest;
import com.example.demo.dto.request.CreateUserRequest;
import com.example.demo.dto.response.DashboardResponse;
import com.example.demo.dto.response.StoreResponse;
import com.example.demo.dto.response.UserResponse;
import com.example.demo.entity.Store;
import com.example.demo.entity.User;
import com.example.demo.repository.RatingRepository;
import com.example.demo.repository.StoreRepository;
import com.example.demo.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final RatingRepository ratingRepository;
    private final PasswordEncoder passwordEncoder;

    public DashboardResponse getDashboard() {
        long totalUsers = userRepository.count();
        long totalStores = storeRepository.count();
        long totalRatings = ratingRepository.count();
        return new DashboardResponse(totalUsers, totalStores, totalRatings);
    }

    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .address(request.getAddress())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();
        User saved = userRepository.save(user);
        return UserResponse.from(saved);
    }

    public StoreResponse createStore(CreateStoreRequest request) {
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new RuntimeException("Owner not found"));
        Store store = Store.builder()
                .name(request.getName())
                .email(request.getEmail())
                .address(request.getAddress())
                .owner(owner)
                .build();
        Store saved = storeRepository.save(store);
        StoreResponse response = StoreResponse.from(saved);
        response.setAverageRating(0.0);
        return response;
    }

    public List<UserResponse> getUsers(String name, String email, String address, String role,
                                        String sortBy, String sortDir) {
        Specification<User> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (name != null && !name.isEmpty())
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            if (email != null && !email.isEmpty())
                predicates.add(cb.like(cb.lower(root.get("email")), "%" + email.toLowerCase() + "%"));
            if (address != null && !address.isEmpty())
                predicates.add(cb.like(cb.lower(root.get("address")), "%" + address.toLowerCase() + "%"));
            if (role != null && !role.isEmpty())
                predicates.add(cb.equal(root.get("role").as(String.class), role.toUpperCase()));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = sortDir != null && sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy != null ? sortBy : "name").descending()
                : Sort.by(sortBy != null ? sortBy : "name").ascending();

        return userRepository.findAll(spec, sort)
                .stream()
                .map(user -> {
                    UserResponse r = UserResponse.from(user);
                    if (user.getRole().name().equals("STORE_OWNER")) {
                        storeRepository.findByOwner(user).ifPresent(store -> {
                            Double avg = ratingRepository.findAverageRatingByStore(store);
                            r.setStoreRating(avg != null ? avg : 0.0);
                        });
                    }
                    return r;
                })
                .collect(Collectors.toList());
    }

    public List<StoreResponse> getStores(String name, String email, String address,
                                          String sortBy, String sortDir) {
        Specification<Store> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (name != null && !name.isEmpty())
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            if (email != null && !email.isEmpty())
                predicates.add(cb.like(cb.lower(root.get("email")), "%" + email.toLowerCase() + "%"));
            if (address != null && !address.isEmpty())
                predicates.add(cb.like(cb.lower(root.get("address")), "%" + address.toLowerCase() + "%"));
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
                    return r;
                })
                .collect(Collectors.toList());
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        UserResponse r = UserResponse.from(user);
        if (user.getRole().name().equals("STORE_OWNER")) {
            storeRepository.findByOwner(user).ifPresent(store -> {
                Double avg = ratingRepository.findAverageRatingByStore(store);
                r.setStoreRating(avg != null ? avg : 0.0);
            });
        }
        return r;
    }
}