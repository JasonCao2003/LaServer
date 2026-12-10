package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`star_tag_link`")
public class StarTagLink {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String tagName;
    private String linkedItem;
    private Long linkedAt;
    private LocalDateTime createdAt;
}
