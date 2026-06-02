package com.lostfound.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.entity.FindGoods;

import java.util.List;

public interface FindGoodsService extends IService<FindGoods> {
    IPage<FindGoods> getFindList(Integer page, Integer size, Integer typeId, String keyword, String address);
    List<FindGoods> getMyFindList(Long userId);
}
