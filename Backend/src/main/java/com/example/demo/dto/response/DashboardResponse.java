package com.example.demo.dto.response;

import lombok.*;

@Data
@AllArgsConstructor
public class DashboardResponse {
    private long totalUsers;
    private long totalStores;
    private long totalRatings;
}