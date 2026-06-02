package com.lostfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("goods_type")
public class GoodsType {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String typeName;

    private Integer sort;
}
