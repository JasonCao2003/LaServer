package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.GameServerMapper;
import com.laserver.api.pojo.GameServer;
import com.laserver.api.service.GameServerService;
import org.springframework.stereotype.Service;

@Service
public class GameServerServiceImpl extends ServiceImpl<GameServerMapper, GameServer> implements GameServerService {
}
