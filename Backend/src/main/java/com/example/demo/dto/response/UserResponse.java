package com.example.demo.dto.response;

import com.example.demo.entity.User;
import com.example.demo.enums.Role;
import lombok.Data;

@Data
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String address;
    private Role role;
    private Double storeRating;

    public static UserResponse from(User user) {
        UserResponse r = new UserResponse();
        r.setId(user.getId());
        r.setName(user.getName());
        r.setEmail(user.getEmail());
        r.setAddress(user.getAddress());
        r.setRole(user.getRole());
        return r;
    }
}