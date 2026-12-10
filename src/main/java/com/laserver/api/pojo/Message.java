package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`message`")
public class Message {

    private String id;
    private String userId;
    private Long receivedAt;
    private Long createdAt;
    private Long updatedAt;
}
