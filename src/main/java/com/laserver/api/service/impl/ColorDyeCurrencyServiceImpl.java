package com.laserver.api.service.impl;

import com.laserver.api.mapper.ColorDyeCurrencyMapper;
import com.laserver.api.pojo.ColorDyeCurrency;
import com.laserver.api.service.ColorDyeCurrencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ColorDyeCurrencyServiceImpl implements ColorDyeCurrencyService {

    private final ColorDyeCurrencyMapper colorDyeCurrencyMapper;

    @Override
    public List<ColorDyeCurrency> listByUserId(String userId) {
        return colorDyeCurrencyMapper.selectByUserId(userId);
    }

    @Override
    public ColorDyeCurrency getByKey(String userId, String colorName) {
        return colorDyeCurrencyMapper.selectByKey(userId, colorName);
    }

    @Override
    public boolean save(ColorDyeCurrency row) {
        return colorDyeCurrencyMapper.insert(row) > 0;
    }

    @Override
    public boolean updateByKey(ColorDyeCurrency row) {
        return colorDyeCurrencyMapper.updateByKey(row) > 0;
    }

    @Override
    public boolean removeByKey(String userId, String colorName) {
        return colorDyeCurrencyMapper.deleteByKey(userId, colorName) > 0;
    }
}
