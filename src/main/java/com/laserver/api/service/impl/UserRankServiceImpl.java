package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserRankMapper;
import com.laserver.api.pojo.UserRank;
import com.laserver.api.service.UserRankService;
import org.springframework.stereotype.Service;

@Service
public class UserRankServiceImpl extends ServiceImpl<UserRankMapper, UserRank>
        implements UserRankService {
}
