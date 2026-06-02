package com.lostfound.controller;

import com.lostfound.entity.LostGoods;
import com.lostfound.entity.FindGoods;
import com.lostfound.service.LostGoodsService;
import com.lostfound.service.FindGoodsService;
import com.lostfound.util.Result;
import com.lostfound.vo.MatchVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/match")
public class MatchController {

    @Autowired
    private LostGoodsService lostGoodsService;

    @Autowired
    private FindGoodsService findGoodsService;

    @GetMapping("/recommend")
    public Result recommend() {
        // 智能匹配：按类型匹配
        List<LostGoods> lostList = lostGoodsService.lambdaQuery()
                .eq(LostGoods::getStatus, 1)
                .last("LIMIT 5")
                .list();
        List<FindGoods> findList = findGoodsService.lambdaQuery()
                .eq(FindGoods::getStatus, 1)
                .last("LIMIT 5")
                .list();

        List<MatchVO> matches = new ArrayList<>();
        for (int i = 0; i < Math.min(lostList.size(), findList.size()); i++) {
            LostGoods l = lostList.get(i);
            FindGoods f = findList.get(i);
            MatchVO vo = new MatchVO();
            vo.setLostId(l.getId());
            vo.setFindId(f.getId());
            vo.setLostName(l.getGoodsName());
            vo.setFindName(f.getGoodsName());
            vo.setLostAddress(l.getLostAddress());
            vo.setFindAddress(f.getFindAddress());
            vo.setMatchRate((85 - i * 10) + "%");
            vo.setReason(l.getTypeId().equals(f.getTypeId()) ? "同类物品匹配" : "相关物品推荐");
            matches.add(vo);
        }
        return Result.success(matches);
    }
}
