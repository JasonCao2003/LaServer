package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("`user`")
public class User {

    @TableId(value = "`id`", type = IdType.INPUT)
    private String id;
    private String device;
    private String deviceIdentifier;
    private String session;
    private String recoveryToken;
    private Long version;
    private String platform;
    private Long isBanned;
    private Long banDuration;
    private Long banStartTime;
    private Long banEndTime;
    private Long isAuthorized;
    private String ipAddress;
    private Long createdAt;
    private String remark;
    private String deviceName;
    private String deviceType;
    private String deviceModel;
    private String deviceOs;
    private String userAgent;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDevice() {
        return device;
    }

    public void setDevice(String device) {
        this.device = device;
    }

    public String getDeviceIdentifier() {
        return deviceIdentifier;
    }

    public void setDeviceIdentifier(String deviceIdentifier) {
        this.deviceIdentifier = deviceIdentifier;
    }

    public String getSession() {
        return session;
    }

    public void setSession(String session) {
        this.session = session;
    }

    public String getRecoveryToken() {
        return recoveryToken;
    }

    public void setRecoveryToken(String recoveryToken) {
        this.recoveryToken = recoveryToken;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public Long getIsBanned() {
        return isBanned;
    }

    public void setIsBanned(Long isBanned) {
        this.isBanned = isBanned;
    }

    public Long getBanDuration() {
        return banDuration;
    }

    public void setBanDuration(Long banDuration) {
        this.banDuration = banDuration;
    }

    public Long getBanStartTime() {
        return banStartTime;
    }

    public void setBanStartTime(Long banStartTime) {
        this.banStartTime = banStartTime;
    }

    public Long getBanEndTime() {
        return banEndTime;
    }

    public void setBanEndTime(Long banEndTime) {
        this.banEndTime = banEndTime;
    }

    public Long getIsAuthorized() {
        return isAuthorized;
    }

    public void setIsAuthorized(Long isAuthorized) {
        this.isAuthorized = isAuthorized;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
    }

    public String getDeviceOs() {
        return deviceOs;
    }

    public void setDeviceOs(String deviceOs) {
        this.deviceOs = deviceOs;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
}
