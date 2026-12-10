package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`free_gift`")
public class FreeGift {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String senderId;
    private String receiverId;
    private String giftType;
    private String giftId;
    private Long sentAt;
    private Boolean received;
    private Long receivedAt;
    private Long expiresAt;
    private LocalDateTime createdAt;
}
