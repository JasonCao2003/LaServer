package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`request_log`")
public class RequestLog {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String path;
    private String method;
    private Long statusCode;
    private String bodyResp;
    private String updatedAt;
}
