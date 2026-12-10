package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`user_consumable`")
public class UserConsumable {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private Long consumableId;
    private Long cooldownUntil;
    private Long quantity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
