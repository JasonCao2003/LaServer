package com.laserver.api.dto.geonote;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeonoteCreateRequest extends UserSessionRequest {

    private String message;
    private String msg;
    private String content;
    private String text;
    private String authorName;
    private String name;
    private String creatorNickname;
    private String poolType;
    private String poolName;
    private Object levelId;
    private Long levelHash;
    private Object pos;
    private Object position;
    private Object location;
    private Double posX;
    private Double posY;
    private Double posZ;
    private Long parentGuid;
    private Object parentRelPos;
    private Object camDir;

    public String resolveMessage() {
        for (String s : new String[]{message, msg, content, text}) {
            if (StrUtil.isNotBlank(s)) {
                return s.trim();
            }
        }
        return "";
    }

    public String resolveAuthorName() {
        for (String s : new String[]{authorName, name, creatorNickname}) {
            if (StrUtil.isNotBlank(s)) {
                return s.trim();
            }
        }
        return "";
    }
}
