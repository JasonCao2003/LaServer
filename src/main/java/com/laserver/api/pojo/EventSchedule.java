package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`event_schedule`")
public class EventSchedule {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String name;
    private String duration;
    private String when;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
