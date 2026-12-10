package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`serendipity_match`")
public class SerendipityMatch {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String matchedUserId;
    private String matchType;
    private Double matchScore;
    private Long matchedAt;
    private Long expiresAt;
    private String status;
    private LocalDateTime createdAt;
}
