package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.InviteMapper;
import com.laserver.api.pojo.Invite;
import com.laserver.api.service.InviteService;
import org.springframework.stereotype.Service;

@Service
public class InviteServiceImpl extends ServiceImpl<InviteMapper, Invite>
        implements InviteService {
}
