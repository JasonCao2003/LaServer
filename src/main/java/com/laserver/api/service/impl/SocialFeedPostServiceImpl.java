package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.SocialFeedPostMapper;
import com.laserver.api.pojo.SocialFeedPost;
import com.laserver.api.service.SocialFeedPostService;
import org.springframework.stereotype.Service;

@Service
public class SocialFeedPostServiceImpl extends ServiceImpl<SocialFeedPostMapper, SocialFeedPost>
        implements SocialFeedPostService {
}
