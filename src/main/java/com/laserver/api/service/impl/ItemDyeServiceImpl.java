package com.laserver.api.service.impl;

import com.laserver.api.mapper.ItemDyeMapper;
import com.laserver.api.pojo.ItemDye;
import com.laserver.api.service.ItemDyeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemDyeServiceImpl implements ItemDyeService {

    private final ItemDyeMapper itemDyeMapper;

    @Override
    public List<ItemDye> listByUserId(String userId) {
        return itemDyeMapper.selectByUserId(userId);
    }

    @Override
    public ItemDye getByKey(String userId, String unlockName) {
        return itemDyeMapper.selectByKey(userId, unlockName);
    }

    @Override
    public boolean save(ItemDye row) {
        return itemDyeMapper.insert(row) > 0;
    }

    @Override
    public boolean updateByKey(ItemDye row) {
        return itemDyeMapper.updateByKey(row) > 0;
    }

    @Override
    public boolean removeByKey(String userId, String unlockName) {
        return itemDyeMapper.deleteByKey(userId, unlockName) > 0;
    }
}
