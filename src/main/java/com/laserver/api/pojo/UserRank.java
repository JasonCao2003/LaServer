package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`user_rank`")
public class UserRank {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private Double socialRank;
    private Boolean isShepherd;
    private Boolean isBeginner;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
