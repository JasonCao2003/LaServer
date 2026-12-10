package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.FollowRelationshipMapper;
import com.laserver.api.pojo.FollowRelationship;
import com.laserver.api.service.FollowRelationshipService;
import org.springframework.stereotype.Service;

@Service
public class FollowRelationshipServiceImpl extends ServiceImpl<FollowRelationshipMapper, FollowRelationship>
        implements FollowRelationshipService {
}
