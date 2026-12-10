package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`season_unlock`")
public class SeasonUnlock {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String unlockType;
    private String name;
    private Long createdAt;
    private Boolean ack;
    private LocalDateTime updatedAt;
}
