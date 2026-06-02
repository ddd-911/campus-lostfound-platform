package com.lostfound.controller;

import com.lostfound.entity.Admin;
import com.lostfound.entity.FindGoods;
import com.lostfound.entity.GoodsType;
import com.lostfound.entity.LostGoods;
import com.lostfound.entity.StudentUser;
import com.lostfound.mapper.*;
import com.lostfound.service.AdminService;
import com.lostfound.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private StudentUserMapper studentUserMapper;

    @Autowired
    private LostGoodsMapper lostGoodsMapper;

    @Autowired
    private FindGoodsMapper findGoodsMapper;

    @Autowired
    private GoodsTypeMapper goodsTypeMapper;

    @PostMapping("/login")
    public Result login(@RequestBody Admin admin) {
        return adminService.login(admin.getAdminName(), admin.getPassword());
    }

    @GetMapping("/statistics")
    public Result getStatistics() {
        Map<String, Object> data = new HashMap<>();

        // 总数统计
        long totalLost = lostGoodsMapper.selectCount(null);
        long totalFind = findGoodsMapper.selectCount(null);
        long totalClaimed = lostGoodsMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<LostGoods>()
                        .eq(LostGoods::getStatus, 3)
        ) + findGoodsMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FindGoods>()
                        .eq(FindGoods::getStatus, 3)
        );
        long totalUsers = studentUserMapper.selectCount(null);

        data.put("totalLost", totalLost);
        data.put("totalFind", totalFind);
        data.put("totalClaimed", totalClaimed);
        data.put("totalUsers", totalUsers);

        // 物品类型占比（使用原 Mock 数据格式）
        List<Map<String, Object>> typeStats = new ArrayList<>();
        List<GoodsType> types = goodsTypeMapper.selectList(null);
        for (GoodsType t : types) {
            long lostCount = lostGoodsMapper.selectCount(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<LostGoods>()
                            .eq(LostGoods::getTypeId, t.getId())
            );
            long findCount = findGoodsMapper.selectCount(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FindGoods>()
                            .eq(FindGoods::getTypeId, t.getId())
            );
            if (lostCount + findCount > 0) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", t.getTypeName());
                item.put("value", lostCount + findCount);
                typeStats.add(item);
            }
        }
        data.put("typeStats", typeStats);

        // 月度趋势（简化：取最近6个月）
        List<Map<String, Object>> monthlyTrend = new ArrayList<>();
        String[] months = {"7月","8月","9月","10月","11月","12月"};
        for (String month : months) {
            Map<String, Object> item = new HashMap<>();
            item.put("month", month);
            item.put("lost", 0);
            item.put("find", 0);
            item.put("claimed", 0);
            monthlyTrend.add(item);
        }
        data.put("monthlyTrend", monthlyTrend);

        // 认领率
        long total = totalLost + totalFind;
        data.put("claimRate", total > 0 ? Math.round(totalClaimed * 1000.0 / total) / 10.0 : 0);

        return Result.success(data);
    }
}
