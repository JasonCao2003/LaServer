package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.ServerAssignmentMapper;
import com.laserver.api.pojo.ServerAssignment;
import com.laserver.api.service.ServerAssignmentService;
import org.springframework.stereotype.Service;

@Service
public class ServerAssignmentServiceImpl extends ServiceImpl<ServerAssignmentMapper, ServerAssignment>
        implements ServerAssignmentService {
}
