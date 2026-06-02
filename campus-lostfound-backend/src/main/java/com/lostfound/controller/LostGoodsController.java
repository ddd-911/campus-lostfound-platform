package com.lostfound.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lostfound.entity.LostGoods;
import com.lostfound.service.LostGoodsService;
import com.lostfound.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lost")
public class LostGoodsController {

    @Autowired
    private LostGoodsService lostGoodsService;

    @GetMapping("/list")
    public Result list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer typeId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String address) {
        IPage<LostGoods> result = lostGoodsService.getLostList(page, size, typeId, keyword, address);
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result detail(@PathVariable Long id) {
        LostGoods goods = lostGoodsService.getById(id);
        return Result.success(goods);
    }

    @PostMapping("/publish")
    public Result publish(@RequestBody LostGoods goods) {
        goods.setStatus(0);
        lostGoodsService.save(goods);
        return Result.success("发布成功，等待管理员审核", goods);
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        lostGoodsService.removeById(id);
        return Result.success("删除成功");
    }

    @GetMapping("/my/{userId}")
    public Result myList(@PathVariable Long userId) {
        List<LostGoods> list = lostGoodsService.getMyLostList(userId);
        return Result.success(list);
    }

    @PutMapping("/audit")
    public Result audit(@RequestParam Long id, @RequestParam Integer status) {
        LostGoods goods = lostGoodsService.getById(id);
        if (goods != null) {
            goods.setStatus(status);
            lostGoodsService.updateById(goods);
        }
        String msg = status == 1 ? "审核通过" : "审核驳回";
        return Result.success(msg);
    }
}
