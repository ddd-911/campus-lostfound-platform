package com.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.entity.GoodsType;
import com.lostfound.entity.LostGoods;
import com.lostfound.entity.StudentUser;
import com.lostfound.mapper.GoodsTypeMapper;
import com.lostfound.mapper.LostGoodsMapper;
import com.lostfound.mapper.StudentUserMapper;
import com.lostfound.service.LostGoodsService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LostGoodsServiceImpl extends ServiceImpl<LostGoodsMapper, LostGoods> implements LostGoodsService {

    @Autowired
    private StudentUserMapper studentUserMapper;

    @Autowired
    private GoodsTypeMapper goodsTypeMapper;

    /**
     * 给 LostGoods 对象填充 userName、typeName、phone
     */
    private void enrich(LostGoods goods) {
        if (goods == null) return;
        // 查用户名
        StudentUser user = studentUserMapper.selectById(goods.getUserId());
        if (user != null) {
            goods.setUserName(user.getRealName());
            goods.setPhone(user.getPhone());
        }
        // 查分类名
        GoodsType type = goodsTypeMapper.selectById(goods.getTypeId());
        if (type != null) {
            goods.setTypeName(type.getTypeName());
        }
    }

    @Override
    public IPage<LostGoods> getLostList(Integer page, Integer size, Integer typeId, String keyword, String address) {
        LambdaQueryWrapper<LostGoods> wrapper = new LambdaQueryWrapper<>();
        if (typeId != null) {
            wrapper.eq(LostGoods::getTypeId, typeId);
        }
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.like(LostGoods::getGoodsName, keyword)
                   .or().like(LostGoods::getGoodsDesc, keyword);
        }
        if (StringUtils.isNotBlank(address)) {
            wrapper.like(LostGoods::getLostAddress, address);
        }
        wrapper.orderByDesc(LostGoods::getCreateTime);
        IPage<LostGoods> result = this.page(new Page<>(page, size), wrapper);
        // 填充关联数据
        for (LostGoods goods : result.getRecords()) {
            enrich(goods);
        }
        return result;
    }

    @Override
    public LostGoods getById(java.io.Serializable id) {
        LostGoods goods = baseMapper.selectById(id);
        enrich(goods);
        return goods;
    }

    /**
     * 获取用户的失物列表（含关联数据）
     */
    public List<LostGoods> getMyLostList(Long userId) {
        LambdaQueryWrapper<LostGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LostGoods::getUserId, userId)
               .orderByDesc(LostGoods::getCreateTime);
        List<LostGoods> list = this.list(wrapper);
        for (LostGoods goods : list) {
            enrich(goods);
        }
        return list;
    }
}
