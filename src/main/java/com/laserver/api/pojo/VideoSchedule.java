package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`video_schedule`")
public class VideoSchedule {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String channel;
    private String event;
    private Long preshowSeconds;
    private String playlist;
    private Boolean loop;
    private Long gapSeconds;
    private Long postshowSeconds;
    private Boolean silencePlease;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
