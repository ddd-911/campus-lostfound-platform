package com.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.entity.FindGoods;
import com.lostfound.entity.GoodsType;
import com.lostfound.entity.StudentUser;
import com.lostfound.mapper.FindGoodsMapper;
import com.lostfound.mapper.GoodsTypeMapper;
import com.lostfound.mapper.StudentUserMapper;
import com.lostfound.service.FindGoodsService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FindGoodsServiceImpl extends ServiceImpl<FindGoodsMapper, FindGoods> implements FindGoodsService {

    @Autowired
    private StudentUserMapper studentUserMapper;

    @Autowired
    private GoodsTypeMapper goodsTypeMapper;

    private void enrich(FindGoods goods) {
        if (goods == null) return;
        StudentUser user = studentUserMapper.selectById(goods.getUserId());
        if (user != null) {
            goods.setUserName(user.getRealName());
            goods.setPhone(user.getPhone());
        }
        GoodsType type = goodsTypeMapper.selectById(goods.getTypeId());
        if (type != null) {
            goods.setTypeName(type.getTypeName());
        }
    }

    @Override
    public IPage<FindGoods> getFindList(Integer page, Integer size, Integer typeId, String keyword, String address) {
        LambdaQueryWrapper<FindGoods> wrapper = new LambdaQueryWrapper<>();
        if (typeId != null) wrapper.eq(FindGoods::getTypeId, typeId);
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.like(FindGoods::getGoodsName, keyword)
                   .or().like(FindGoods::getGoodsDesc, keyword);
        }
        if (StringUtils.isNotBlank(address)) {
            wrapper.like(FindGoods::getFindAddress, address);
        }
        wrapper.orderByDesc(FindGoods::getCreateTime);
        IPage<FindGoods> result = this.page(new Page<>(page, size), wrapper);
        for (FindGoods goods : result.getRecords()) enrich(goods);
        return result;
    }

    @Override
    public FindGoods getById(java.io.Serializable id) {
        FindGoods goods = baseMapper.selectById(id);
        enrich(goods);
        return goods;
    }

    @Override
    public List<FindGoods> getMyFindList(Long userId) {
        LambdaQueryWrapper<FindGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FindGoods::getUserId, userId).orderByDesc(FindGoods::getCreateTime);
        List<FindGoods> list = this.list(wrapper);
        for (FindGoods goods : list) enrich(goods);
        return list;
    }
}
