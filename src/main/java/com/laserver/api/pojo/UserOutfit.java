package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`user_outfit`")
public class UserOutfit {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private Long wingTex;
    private Long wingPat;
    private Long wingMask;
    private Long wingId;
    private Long voice;
    private Long seed;
    private Double scale;
    private Long refreshversion;
    private Long propTex;
    private Long propPat;
    private Long propMask;
    private Long propId;
    private Long neckTex;
    private Long neckPat;
    private Long neckMask;
    private Long neckId;
    private Long maskTex;
    private Long maskPat;
    private Long maskMask;
    private Long maskId;
    private Long hornTex;
    private Long hornPat;
    private Long hornMask;
    private Long hornId;
    private Double height;
    private Long hatTex;
    private Long hatPat;
    private Long hatMask;
    private Long hatId;
    private Long hairTex;
    private Long hairPat;
    private Long hairMask;
    private Long hairId;
    private Long feetTex;
    private Long feetPat;
    private Long feetMask;
    private Long feetId;
    private Long faceTex;
    private Long facePat;
    private Long faceMask;
    private Long faceId;
    private Long bodyTex;
    private Long bodyPat;
    private Long bodyMask;
    private Long bodyId;
    private String attitude;
    private Long armsId;
    private LocalDateTime updatedAt;
}
