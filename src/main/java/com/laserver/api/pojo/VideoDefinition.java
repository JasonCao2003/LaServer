package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`video_definition`")
public class VideoDefinition {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String name;
    private Long duration;
    private String location;
    private String subtitleBase;
    private Boolean hasTranslations;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
