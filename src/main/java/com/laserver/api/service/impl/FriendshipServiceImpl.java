package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.FriendshipMapper;
import com.laserver.api.pojo.Friendship;
import com.laserver.api.service.FriendshipService;
import org.springframework.stereotype.Service;

@Service
public class FriendshipServiceImpl extends ServiceImpl<FriendshipMapper, Friendship>
        implements FriendshipService {
}
