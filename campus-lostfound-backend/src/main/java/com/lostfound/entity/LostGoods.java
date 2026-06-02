package com.lostfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("lost_goods")
public class LostGoods {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Integer typeId;

    private String goodsName;

    private String lostAddress;

    private LocalDateTime lostTime;

    private String goodsDesc;

    private String goodsImg;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // 非数据库字段（关联查询用）
    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String typeName;

    @TableField(exist = false)
    private String phone;
}
