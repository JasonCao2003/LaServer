package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("`boat_follow`")
public class BoatFollow {

    private String userId;
    private String creator;
    private String nickname;
    private String lastModified;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getLastModified() {
        return lastModified;
    }

    public void setLastModified(String lastModified) {
        this.lastModified = lastModified;
    }
}
