package com.laserver.api.dto.economy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 锻造档位响应对象。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForgeRateVo {

    private String sourceType;
    private Long currentTier;
    private Long currentLevel;
    private Double tierCompletion;
    private Double levelCompletion;
    private Long levelTierIndex;
    private Long levelTierCount;
    private Boolean resetAcknowledged;
    private Boolean enabled;
}
