package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("`color_dye_currency`")
public class ColorDyeCurrency {

    private String userId;
    private String colorName;
    private Long value;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getColorName() {
        return colorName;
    }

    public void setColorName(String colorName) {
        this.colorName = colorName;
    }

    public Long getValue() {
        return value;
    }

    public void setValue(Long value) {
        this.value = value;
    }
}
