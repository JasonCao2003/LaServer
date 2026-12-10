package com.laserver.api.dto.socialfeed;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SocialFeedActionRequest extends UserSessionRequest {

    private String socialFeedId;
    private String feedId;
    private String id;
    private List<String> socialFeedIds;
    private List<String> feedIds;
    private List<String> ids;
    private String authorId;
    private Boolean liked;
    private Boolean superLiked;
    private Boolean hidden;
    private String message;
    private String poolType;
    private String poolName;
    private Map<String, Object> extraData;
    private Boolean commentsEnabled;
    private List<String> tags;
    @JsonProperty("private")
    private Boolean isPrivate;

    public String resolveFeedId() {
        if (StrUtil.isNotBlank(socialFeedId)) {
            return socialFeedId.trim();
        }
        if (StrUtil.isNotBlank(feedId)) {
            return feedId.trim();
        }
        if (StrUtil.isNotBlank(id)) {
            return id.trim();
        }
        for (List<String> list : List.of(
                socialFeedIds != null ? socialFeedIds : List.of(),
                feedIds != null ? feedIds : List.of(),
                ids != null ? ids : List.of())) {
            for (String s : list) {
                if (StrUtil.isNotBlank(s)) {
                    return s.trim();
                }
            }
        }
        return "";
    }
}
