package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`event_currency_def`")
public class EventCurrencyDef {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String currencyId;
    private String eventName;
    private String nameStringKey;
    private String hudIcon;
    private String clientCurrency;
    private Long forgeCost;
    private String forgeRateResetEvent;
    private Boolean purchasable;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
