package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.FreeGiftMapper;
import com.laserver.api.pojo.FreeGift;
import com.laserver.api.service.FreeGiftService;
import org.springframework.stereotype.Service;

@Service
public class FreeGiftServiceImpl extends ServiceImpl<FreeGiftMapper, FreeGift>
        implements FreeGiftService {
}
