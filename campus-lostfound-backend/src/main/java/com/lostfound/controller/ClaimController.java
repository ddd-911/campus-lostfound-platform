package com.lostfound.controller;

import com.lostfound.entity.*;
import com.lostfound.service.ClaimRecordService;
import com.lostfound.mapper.*;
import com.lostfound.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/claim")
public class ClaimController {

    @Autowired
    private ClaimRecordService claimRecordService;

    @Autowired
    private StudentUserMapper studentUserMapper;

    @Autowired
    private LostGoodsMapper lostGoodsMapper;

    @Autowired
    private FindGoodsMapper findGoodsMapper;

    @PostMapping("/submit")
    public Result submit(@RequestBody ClaimRecord claim) {
        claim.setCheckStatus(0);
        claimRecordService.save(claim);
        return Result.success("提交成功，等待发布者确认", claim);
    }

    @GetMapping("/my/{userId}")
    public Result myClaims(@PathVariable Long userId) {
        List<ClaimRecord> list = claimRecordService.lambdaQuery()
                .eq(ClaimRecord::getApplyUserId, userId)
                .orderByDesc(ClaimRecord::getCreateTime)
                .list();
        // 填充申请人姓名
        for (ClaimRecord c : list) {
            StudentUser u = studentUserMapper.selectById(c.getApplyUserId());
            if (u != null) c.setApplyUserName(u.getRealName());
        }
        return Result.success(list);
    }

    //发布人收到的认领/线索申请
    @GetMapping("/received/{userId}")
    public Result receivedClaims(@PathVariable Long userId) {
        // 查找该用户发布的所有失物ID
        List<Long> lostIds = lostGoodsMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<LostGoods>()
                        .eq(LostGoods::getUserId, userId)
                        .select(LostGoods::getId)
        ).stream().map(LostGoods::getId).collect(Collectors.toList());

        // 查找该用户发布的所有拾物ID
        List<Long> findIds = findGoodsMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FindGoods>()
                        .eq(FindGoods::getUserId, userId)
                        .select(FindGoods::getId)
        ).stream().map(FindGoods::getId).collect(Collectors.toList());

        List<ClaimRecord> result = new ArrayList<>();
        if (!lostIds.isEmpty()) {
            result.addAll(claimRecordService.lambdaQuery()
                    .eq(ClaimRecord::getPublishType, 1)
                    .in(ClaimRecord::getPublishId, lostIds)
                    .list());
        }
        if (!findIds.isEmpty()) {
            result.addAll(claimRecordService.lambdaQuery()
                    .eq(ClaimRecord::getPublishType, 2)
                    .in(ClaimRecord::getPublishId, findIds)
                    .list());
        }
        // 填充关联数据
        for (ClaimRecord c : result) {
            StudentUser u = studentUserMapper.selectById(c.getApplyUserId());
            if (u != null) c.setApplyUserName(u.getRealName());
            if (c.getPublishType() == 1) {
                LostGoods g = lostGoodsMapper.selectById(c.getPublishId());
                if (g != null) c.setGoodsName(g.getGoodsName());
            } else {
                FindGoods g = findGoodsMapper.selectById(c.getPublishId());
                if (g != null) c.setGoodsName(g.getGoodsName());
            }
        }
        return Result.success(result);
    }

    @PutMapping("/audit")
    public Result audit(@RequestParam Long id, @RequestParam Integer status) {
        ClaimRecord claim = claimRecordService.getById(id);
        if (claim != null) {
            claim.setCheckStatus(status);
            claimRecordService.updateById(claim);
            // 如果审核通过，同时更新对应物品状态为已认领
            int newStatus = status == 1 ? 3 : 2;
            if (claim.getPublishType() == 1) {
                lostGoodsMapper.updateById(
                    new LostGoods() {{ setId(claim.getPublishId()); setStatus(newStatus); }}
                );
            } else {
                findGoodsMapper.updateById(
                    new FindGoods() {{ setId(claim.getPublishId()); setStatus(newStatus); }}
                );
            }
        }
        String msg = status == 1 ? "已通过，认领完成" : "已驳回";
        return Result.success(msg);
    }
}
