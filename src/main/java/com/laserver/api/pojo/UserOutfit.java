package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`user_outfit`")
public class UserOutfit {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private Long wingTex;
    private Long wingPat;
    private Long wingMask;
    private Long wingId;
    private Long voice;
    private Long seed;
    private Double scale;
    private Long refreshversion;
    private Long propTex;
    private Long propPat;
    private Long propMask;
    private Long propId;
    private Long neckTex;
    private Long neckPat;
    private Long neckMask;
    private Long neckId;
    private Long maskTex;
    private Long maskPat;
    private Long maskMask;
    private Long maskId;
    private Long hornTex;
    private Long hornPat;
    private Long hornMask;
    private Long hornId;
    private Double height;
    private Long hatTex;
    private Long hatPat;
    private Long hatMask;
    private Long hatId;
    private Long hairTex;
    private Long hairPat;
    private Long hairMask;
    private Long hairId;
    private Long feetTex;
    private Long feetPat;
    private Long feetMask;
    private Long feetId;
    private Long faceTex;
    private Long facePat;
    private Long faceMask;
    private Long faceId;
    private Long bodyTex;
    private Long bodyPat;
    private Long bodyMask;
    private Long bodyId;
    private String attitude;
    private Long armsId;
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

    public Long getWingTex() {
        return wingTex;
    }

    public void setWingTex(Long wingTex) {
        this.wingTex = wingTex;
    }

    public Long getWingPat() {
        return wingPat;
    }

    public void setWingPat(Long wingPat) {
        this.wingPat = wingPat;
    }

    public Long getWingMask() {
        return wingMask;
    }

    public void setWingMask(Long wingMask) {
        this.wingMask = wingMask;
    }

    public Long getWingId() {
        return wingId;
    }

    public void setWingId(Long wingId) {
        this.wingId = wingId;
    }

    public Long getVoice() {
        return voice;
    }

    public void setVoice(Long voice) {
        this.voice = voice;
    }

    public Long getSeed() {
        return seed;
    }

    public void setSeed(Long seed) {
        this.seed = seed;
    }

    public Double getScale() {
        return scale;
    }

    public void setScale(Double scale) {
        this.scale = scale;
    }

    public Long getRefreshversion() {
        return refreshversion;
    }

    public void setRefreshversion(Long refreshversion) {
        this.refreshversion = refreshversion;
    }

    public Long getPropTex() {
        return propTex;
    }

    public void setPropTex(Long propTex) {
        this.propTex = propTex;
    }

    public Long getPropPat() {
        return propPat;
    }

    public void setPropPat(Long propPat) {
        this.propPat = propPat;
    }

    public Long getPropMask() {
        return propMask;
    }

    public void setPropMask(Long propMask) {
        this.propMask = propMask;
    }

    public Long getPropId() {
        return propId;
    }

    public void setPropId(Long propId) {
        this.propId = propId;
    }

    public Long getNeckTex() {
        return neckTex;
    }

    public void setNeckTex(Long neckTex) {
        this.neckTex = neckTex;
    }

    public Long getNeckPat() {
        return neckPat;
    }

    public void setNeckPat(Long neckPat) {
        this.neckPat = neckPat;
    }

    public Long getNeckMask() {
        return neckMask;
    }

    public void setNeckMask(Long neckMask) {
        this.neckMask = neckMask;
    }

    public Long getNeckId() {
        return neckId;
    }

    public void setNeckId(Long neckId) {
        this.neckId = neckId;
    }

    public Long getMaskTex() {
        return maskTex;
    }

    public void setMaskTex(Long maskTex) {
        this.maskTex = maskTex;
    }

    public Long getMaskPat() {
        return maskPat;
    }

    public void setMaskPat(Long maskPat) {
        this.maskPat = maskPat;
    }

    public Long getMaskMask() {
        return maskMask;
    }

    public void setMaskMask(Long maskMask) {
        this.maskMask = maskMask;
    }

    public Long getMaskId() {
        return maskId;
    }

    public void setMaskId(Long maskId) {
        this.maskId = maskId;
    }

    public Long getHornTex() {
        return hornTex;
    }

    public void setHornTex(Long hornTex) {
        this.hornTex = hornTex;
    }

    public Long getHornPat() {
        return hornPat;
    }

    public void setHornPat(Long hornPat) {
        this.hornPat = hornPat;
    }

    public Long getHornMask() {
        return hornMask;
    }

    public void setHornMask(Long hornMask) {
        this.hornMask = hornMask;
    }

    public Long getHornId() {
        return hornId;
    }

    public void setHornId(Long hornId) {
        this.hornId = hornId;
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }

    public Long getHatTex() {
        return hatTex;
    }

    public void setHatTex(Long hatTex) {
        this.hatTex = hatTex;
    }

    public Long getHatPat() {
        return hatPat;
    }

    public void setHatPat(Long hatPat) {
        this.hatPat = hatPat;
    }

    public Long getHatMask() {
        return hatMask;
    }

    public void setHatMask(Long hatMask) {
        this.hatMask = hatMask;
    }

    public Long getHatId() {
        return hatId;
    }

    public void setHatId(Long hatId) {
        this.hatId = hatId;
    }

    public Long getHairTex() {
        return hairTex;
    }

    public void setHairTex(Long hairTex) {
        this.hairTex = hairTex;
    }

    public Long getHairPat() {
        return hairPat;
    }

    public void setHairPat(Long hairPat) {
        this.hairPat = hairPat;
    }

    public Long getHairMask() {
        return hairMask;
    }

    public void setHairMask(Long hairMask) {
        this.hairMask = hairMask;
    }

    public Long getHairId() {
        return hairId;
    }

    public void setHairId(Long hairId) {
        this.hairId = hairId;
    }

    public Long getFeetTex() {
        return feetTex;
    }

    public void setFeetTex(Long feetTex) {
        this.feetTex = feetTex;
    }

    public Long getFeetPat() {
        return feetPat;
    }

    public void setFeetPat(Long feetPat) {
        this.feetPat = feetPat;
    }

    public Long getFeetMask() {
        return feetMask;
    }

    public void setFeetMask(Long feetMask) {
        this.feetMask = feetMask;
    }

    public Long getFeetId() {
        return feetId;
    }

    public void setFeetId(Long feetId) {
        this.feetId = feetId;
    }

    public Long getFaceTex() {
        return faceTex;
    }

    public void setFaceTex(Long faceTex) {
        this.faceTex = faceTex;
    }

    public Long getFacePat() {
        return facePat;
    }

    public void setFacePat(Long facePat) {
        this.facePat = facePat;
    }

    public Long getFaceMask() {
        return faceMask;
    }

    public void setFaceMask(Long faceMask) {
        this.faceMask = faceMask;
    }

    public Long getFaceId() {
        return faceId;
    }

    public void setFaceId(Long faceId) {
        this.faceId = faceId;
    }

    public Long getBodyTex() {
        return bodyTex;
    }

    public void setBodyTex(Long bodyTex) {
        this.bodyTex = bodyTex;
    }

    public Long getBodyPat() {
        return bodyPat;
    }

    public void setBodyPat(Long bodyPat) {
        this.bodyPat = bodyPat;
    }

    public Long getBodyMask() {
        return bodyMask;
    }

    public void setBodyMask(Long bodyMask) {
        this.bodyMask = bodyMask;
    }

    public Long getBodyId() {
        return bodyId;
    }

    public void setBodyId(Long bodyId) {
        this.bodyId = bodyId;
    }

    public String getAttitude() {
        return attitude;
    }

    public void setAttitude(String attitude) {
        this.attitude = attitude;
    }

    public Long getArmsId() {
        return armsId;
    }

    public void setArmsId(Long armsId) {
        this.armsId = armsId;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
