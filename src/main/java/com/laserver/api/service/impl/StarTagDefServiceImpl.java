package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.StarTagDefMapper;
import com.laserver.api.pojo.StarTagDef;
import com.laserver.api.service.StarTagDefService;
import org.springframework.stereotype.Service;

@Service
public class StarTagDefServiceImpl extends ServiceImpl<StarTagDefMapper, StarTagDef>
        implements StarTagDefService {
}
