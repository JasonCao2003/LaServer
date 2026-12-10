package com.laserver.api.service;

import com.laserver.api.pojo.ColorDyeCurrency;

import java.util.List;

public interface ColorDyeCurrencyService {

    List<ColorDyeCurrency> listByUserId(String userId);

    ColorDyeCurrency getByKey(String userId, String colorName);

    boolean save(ColorDyeCurrency row);

    boolean updateByKey(ColorDyeCurrency row);

    boolean removeByKey(String userId, String colorName);
}
