package com.example.demo.repository;

import com.example.demo.entity.Rating;
import com.example.demo.entity.Store;
import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    Optional<Rating> findByUserAndStore(User user, Store store);
    List<Rating> findByStore(Store store);

    @Query("SELECT AVG(r.rating) FROM Rating r WHERE r.store = :store")
    Double findAverageRatingByStore(@Param("store") Store store);
}