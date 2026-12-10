package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`user_currency`")
public class UserCurrency {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private Long candles;
    private Long heart;
    private Long heartWax;
    private Long prestige;
    private Long prestigeVip;
    private Long prestigeWax;
    private Long seasonCandle;
    private Long seasonWax;
    @TableField("`season_wax_14`")
    private Long seasonWax14;
    private Long seasonHeart;
    private Long seasonPassToken;
    private Long vip;
    private Long wax;
    private LocalDateTime updatedAt;
}
