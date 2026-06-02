package com.lostfound.controller;

import com.lostfound.entity.GoodsType;
import com.lostfound.service.GoodsTypeService;
import com.lostfound.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/type")
public class GoodsTypeController {

    @Autowired
    private GoodsTypeService goodsTypeService;

    @GetMapping("/list")
    public Result list() {
        List<GoodsType> list = goodsTypeService.list();
        return Result.success(list);
    }

    @PostMapping("/add")
    public Result add(@RequestBody GoodsType type) {
        goodsTypeService.save(type);
        return Result.success("添加成功", type);
    }

    @PutMapping("/update")
    public Result update(@RequestBody GoodsType type) {
        goodsTypeService.updateById(type);
        return Result.success("修改成功");
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        goodsTypeService.removeById(id);
        return Result.success("删除成功");
    }
}
