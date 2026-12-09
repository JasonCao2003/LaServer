package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`video_definition`")
public class VideoDefinition {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String name;
    private Long duration;
    private String location;
    private String subtitleBase;
    private Boolean hasTranslations;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getDuration() {
        return duration;
    }

    public void setDuration(Long duration) {
        this.duration = duration;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getSubtitleBase() {
        return subtitleBase;
    }

    public void setSubtitleBase(String subtitleBase) {
        this.subtitleBase = subtitleBase;
    }

    public Boolean getHasTranslations() {
        return hasTranslations;
    }

    public void setHasTranslations(Boolean hasTranslations) {
        this.hasTranslations = hasTranslations;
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
