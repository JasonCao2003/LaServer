package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`lootbox`")
public class Lootbox {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String lootboxId;
    private String lootboxType;
    private Long quantity;
    private Long acquiredAt;
    private Long expiresAt;
    private Boolean opened;
    private LocalDateTime createdAt;
}
