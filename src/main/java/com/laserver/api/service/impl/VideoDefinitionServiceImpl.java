package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.VideoDefinitionMapper;
import com.laserver.api.pojo.VideoDefinition;
import com.laserver.api.service.VideoDefinitionService;
import org.springframework.stereotype.Service;

@Service
public class VideoDefinitionServiceImpl extends ServiceImpl<VideoDefinitionMapper, VideoDefinition>
        implements VideoDefinitionService {
}
