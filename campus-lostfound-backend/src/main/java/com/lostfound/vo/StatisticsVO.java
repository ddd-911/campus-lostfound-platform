package com.lostfound.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class StatisticsVO {
    private Long totalLost;
    private Long totalFind;
    private Long totalClaimed;
    private Long totalUsers;
    private List<Map<String, Object>> typeStats;
    private List<Map<String, Object>> monthlyTrend;
    private Double claimRate;
}
