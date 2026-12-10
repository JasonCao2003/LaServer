package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.ExternalAccountFriendMapper;
import com.laserver.api.pojo.ExternalAccountFriend;
import com.laserver.api.service.ExternalAccountFriendService;
import org.springframework.stereotype.Service;

@Service
public class ExternalAccountFriendServiceImpl extends ServiceImpl<ExternalAccountFriendMapper, ExternalAccountFriend>
        implements ExternalAccountFriendService {
}
