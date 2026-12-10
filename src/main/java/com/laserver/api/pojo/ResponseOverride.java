package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`response_override`")
public class ResponseOverride {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String path;
    private String body;
    private Long enabled;
    private String updatedAt;
}
