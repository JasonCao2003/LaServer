package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.VideoScheduleMapper;
import com.laserver.api.pojo.VideoSchedule;
import com.laserver.api.service.VideoScheduleService;
import org.springframework.stereotype.Service;

@Service
public class VideoScheduleServiceImpl extends ServiceImpl<VideoScheduleMapper, VideoSchedule>
        implements VideoScheduleService {
}
