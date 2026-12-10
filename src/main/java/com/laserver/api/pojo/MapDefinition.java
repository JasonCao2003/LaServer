package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`map_definition`")
public class MapDefinition {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String defType;
    private String name;
    private String level;
    private String landmark;
    private LocalDateTime createdAt;
}
