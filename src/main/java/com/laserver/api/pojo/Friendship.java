package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`friendship`")
public class Friendship {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String friendId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
