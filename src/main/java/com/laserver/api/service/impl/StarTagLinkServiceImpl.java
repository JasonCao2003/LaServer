package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.StarTagLinkMapper;
import com.laserver.api.pojo.StarTagLink;
import com.laserver.api.service.StarTagLinkService;
import org.springframework.stereotype.Service;

@Service
public class StarTagLinkServiceImpl extends ServiceImpl<StarTagLinkMapper, StarTagLink>
        implements StarTagLinkService {
}
