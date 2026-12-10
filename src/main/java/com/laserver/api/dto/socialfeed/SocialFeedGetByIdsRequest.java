package com.laserver.api.dto.socialfeed;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SocialFeedGetByIdsRequest extends UserSessionRequest {

    private List<String> socialFeedIds;
    private List<String> feedIds;
    private List<String> ids;
    private String socialFeedId;
    private String feedId;

    public List<String> resolveIds() {
        List<String> out = new ArrayList<>();
        addAll(socialFeedIds, out);
        addAll(feedIds, out);
        addAll(ids, out);
        if (socialFeedId != null && !socialFeedId.isBlank()) {
            out.add(socialFeedId);
        }
        if (feedId != null && !feedId.isBlank()) {
            out.add(feedId);
        }
        return out;
    }

    private void addAll(List<String> src, List<String> dst) {
        if (src != null) {
            for (String s : src) {
                if (s != null && !s.isBlank()) {
                    dst.add(s);
                }
            }
        }
    }
}
