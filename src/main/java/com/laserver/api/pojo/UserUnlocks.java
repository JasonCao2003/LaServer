package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("`user_unlocks`")
public class UserUnlocks {

    @TableId(value = "`user_id`", type = IdType.INPUT)
    private String userId;
    private String unlocks;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUnlocks() {
        return unlocks;
    }

    public void setUnlocks(String unlocks) {
        this.unlocks = unlocks;
    }
}
