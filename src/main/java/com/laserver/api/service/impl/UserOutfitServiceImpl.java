package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserOutfitMapper;
import com.laserver.api.pojo.UserOutfit;
import com.laserver.api.service.UserOutfitService;
import org.springframework.stereotype.Service;

@Service
public class UserOutfitServiceImpl extends ServiceImpl<UserOutfitMapper, UserOutfit>
        implements UserOutfitService {
}
