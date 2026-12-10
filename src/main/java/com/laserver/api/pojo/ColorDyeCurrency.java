package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`color_dye_currency`")
public class ColorDyeCurrency {

    private String userId;
    private String colorName;
    private Long value;
}
