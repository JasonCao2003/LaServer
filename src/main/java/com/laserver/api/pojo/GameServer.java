package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`game_server`")
public class GameServer {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String serverUri;
    private String region;
    private Long capacity;
    private Long currentPlayers;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
