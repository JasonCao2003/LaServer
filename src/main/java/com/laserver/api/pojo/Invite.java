package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`invite`")
public class Invite {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String inviterUserId;
    private String tokenId;
    private String formattedCode;
    private String nickname;
    private String friendId;
    private Long created;
    private LocalDateTime updatedAt;
}
