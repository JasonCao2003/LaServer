package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.TrustActivityDefMapper;
import com.laserver.api.pojo.TrustActivityDef;
import com.laserver.api.service.TrustActivityDefService;
import org.springframework.stereotype.Service;

@Service
public class TrustActivityDefServiceImpl extends ServiceImpl<TrustActivityDefMapper, TrustActivityDef>
        implements TrustActivityDefService {
}
