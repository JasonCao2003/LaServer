package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`level_pickup`")
public class LevelPickup {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private Long level;
    private String emitterName;
    private String eventName;
    private Long preactiveDuration;
    private String poolName;
    private Long poolAmount;
    private Long lastChunkSeq;
    private Long emitInterval;
    private String currencyType;
    private Long collected;
    private Long chunksPerEmit;
    private String chunkSizeLikelihood;
    private String chunkSizeAmount;
    private Long activeDuration;
    private LocalDateTime createdAt;
}
