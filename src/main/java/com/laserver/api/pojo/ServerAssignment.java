package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`server_assignment`")
public class ServerAssignment {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String serverUri;
    private Long moveTs;
    private String signature;
    private String sig;
    private Boolean psOnly;
    private Long platformFilter;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getServerUri() {
        return serverUri;
    }

    public void setServerUri(String serverUri) {
        this.serverUri = serverUri;
    }

    public Long getMoveTs() {
        return moveTs;
    }

    public void setMoveTs(Long moveTs) {
        this.moveTs = moveTs;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getSig() {
        return sig;
    }

    public void setSig(String sig) {
        this.sig = sig;
    }

    public Boolean getPsOnly() {
        return psOnly;
    }

    public void setPsOnly(Boolean psOnly) {
        this.psOnly = psOnly;
    }

    public Long getPlatformFilter() {
        return platformFilter;
    }

    public void setPlatformFilter(Long platformFilter) {
        this.platformFilter = platformFilter;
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
