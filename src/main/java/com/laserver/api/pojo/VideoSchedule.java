package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`video_schedule`")
public class VideoSchedule {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String channel;
    private String event;
    private Long preshowSeconds;
    private String playlist;
    private Boolean loop;
    private Long gapSeconds;
    private Long postshowSeconds;
    private Boolean silencePlease;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public Long getPreshowSeconds() {
        return preshowSeconds;
    }

    public void setPreshowSeconds(Long preshowSeconds) {
        this.preshowSeconds = preshowSeconds;
    }

    public String getPlaylist() {
        return playlist;
    }

    public void setPlaylist(String playlist) {
        this.playlist = playlist;
    }

    public Boolean getLoop() {
        return loop;
    }

    public void setLoop(Boolean loop) {
        this.loop = loop;
    }

    public Long getGapSeconds() {
        return gapSeconds;
    }

    public void setGapSeconds(Long gapSeconds) {
        this.gapSeconds = gapSeconds;
    }

    public Long getPostshowSeconds() {
        return postshowSeconds;
    }

    public void setPostshowSeconds(Long postshowSeconds) {
        this.postshowSeconds = postshowSeconds;
    }

    public Boolean getSilencePlease() {
        return silencePlease;
    }

    public void setSilencePlease(Boolean silencePlease) {
        this.silencePlease = silencePlease;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
