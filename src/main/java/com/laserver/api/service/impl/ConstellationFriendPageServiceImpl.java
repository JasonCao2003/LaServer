package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.ConstellationFriendPageMapper;
import com.laserver.api.pojo.ConstellationFriendPage;
import com.laserver.api.service.ConstellationFriendPageService;
import org.springframework.stereotype.Service;

@Service
public class ConstellationFriendPageServiceImpl extends ServiceImpl<ConstellationFriendPageMapper, ConstellationFriendPage>
        implements ConstellationFriendPageService {
}
