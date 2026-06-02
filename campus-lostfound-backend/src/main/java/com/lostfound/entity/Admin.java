package com.lostfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("admin")
public class Admin {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String adminName;

    private String password;

    private String adminNick;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
