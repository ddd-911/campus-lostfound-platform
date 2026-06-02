package com.lostfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("claim_record")
public class ClaimRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer publishType;

    private Long publishId;

    private Long applyUserId;

    private String applyDesc;

    private Integer checkStatus;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String applyUserName;

    @TableField(exist = false)
    private String goodsName;
}
