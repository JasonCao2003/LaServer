package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.SocialFeedLikeMapper;
import com.laserver.api.pojo.SocialFeedLike;
import com.laserver.api.service.SocialFeedLikeService;
import org.springframework.stereotype.Service;

@Service
public class SocialFeedLikeServiceImpl extends ServiceImpl<SocialFeedLikeMapper, SocialFeedLike>
        implements SocialFeedLikeService {
}
