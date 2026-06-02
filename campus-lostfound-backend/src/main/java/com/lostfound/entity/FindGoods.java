package com.lostfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("find_goods")
public class FindGoods {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Integer typeId;

    private String goodsName;

    private String findAddress;

    private LocalDateTime findTime;

    private String goodsDesc;

    private String goodsImg;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // 非数据库字段
    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String typeName;

    @TableField(exist = false)
    private String phone;
}
