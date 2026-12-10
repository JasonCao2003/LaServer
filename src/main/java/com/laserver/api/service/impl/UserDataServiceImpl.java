package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserDataMapper;
import com.laserver.api.pojo.UserData;
import com.laserver.api.service.UserDataService;
import org.springframework.stereotype.Service;

@Service
public class UserDataServiceImpl extends ServiceImpl<UserDataMapper, UserData>
        implements UserDataService {
}
