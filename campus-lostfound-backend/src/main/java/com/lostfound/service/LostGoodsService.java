package com.lostfound.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.entity.LostGoods;

import java.util.List;

public interface LostGoodsService extends IService<LostGoods> {
    IPage<LostGoods> getLostList(Integer page, Integer size, Integer typeId, String keyword, String address);
    List<LostGoods> getMyLostList(Long userId);
}
