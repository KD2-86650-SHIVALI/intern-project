package com.example.demo.controller;

import com.example.demo.dto.request.RatingRequest;
import com.example.demo.dto.response.StoreResponse;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/stores")
    public ResponseEntity<List<StoreResponse>> getStores(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(userService.getStores(search, sortBy, sortDir,
                userDetails.getUsername()));
    }

    @PostMapping("/ratings")
    public ResponseEntity<String> submitRating(
            @Valid @RequestBody RatingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        userService.submitOrUpdateRating(request, userDetails.getUsername());
        return ResponseEntity.ok("Rating submitted successfully");
    }

    @PutMapping("/ratings")
    public ResponseEntity<String> updateRating(
            @Valid @RequestBody RatingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        userService.submitOrUpdateRating(request, userDetails.getUsername());
        return ResponseEntity.ok("Rating updated successfully");
    }
}