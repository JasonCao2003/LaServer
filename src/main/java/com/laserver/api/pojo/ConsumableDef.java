package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`consumable_def`")
public class ConsumableDef {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private Long consumableId;
    private String name;
    private Long buffId;
    private Double cooldown;
    private String icon;
    private String event;
    private Boolean isToy;
    private String type;
    private String param;
    private LocalDateTime createdAt;
}
