package com.example.demo.repository;

import com.example.demo.entity.Store;
import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Long>,
        JpaSpecificationExecutor<Store> {
    Optional<Store> findByOwner(User owner);
}