package com.example.demo.dto.response;

import com.example.demo.entity.Store;
import lombok.Data;

@Data
public class StoreResponse {
    private Long id;
    private String name;
    private String email;
    private String address;
    private Double averageRating;
    private Integer userRating;

    public static StoreResponse from(Store store) {
        StoreResponse r = new StoreResponse();
        r.setId(store.getId());
        r.setName(store.getName());
        r.setEmail(store.getEmail());
        r.setAddress(store.getAddress());
        return r;
    }
}