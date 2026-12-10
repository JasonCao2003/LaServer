package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UnlockItemMapper;
import com.laserver.api.pojo.UnlockItem;
import com.laserver.api.service.UnlockItemService;
import org.springframework.stereotype.Service;

@Service
public class UnlockItemServiceImpl extends ServiceImpl<UnlockItemMapper, UnlockItem>
        implements UnlockItemService {
}
