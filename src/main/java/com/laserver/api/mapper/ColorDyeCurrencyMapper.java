package com.laserver.api.mapper;

import com.laserver.api.pojo.ColorDyeCurrency;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ColorDyeCurrencyMapper {

    @Select("SELECT `user_id`, `color_name`, `value` FROM `color_dye_currency` WHERE `user_id` = #{userId}")
    List<ColorDyeCurrency> selectByUserId(@Param("userId") String userId);

    @Select("SELECT `user_id`, `color_name`, `value` FROM `color_dye_currency` WHERE `user_id` = #{userId} AND `color_name` = #{colorName}")
    ColorDyeCurrency selectByKey(@Param("userId") String userId, @Param("colorName") String colorName);

    @Insert("INSERT INTO `color_dye_currency` (`user_id`, `color_name`, `value`) VALUES (#{userId}, #{colorName}, #{value})")
    int insert(ColorDyeCurrency row);

    @Update("UPDATE `color_dye_currency` SET `value` = #{value} WHERE `user_id` = #{userId} AND `color_name` = #{colorName}")
    int updateByKey(ColorDyeCurrency row);

    @Delete("DELETE FROM `color_dye_currency` WHERE `user_id` = #{userId} AND `color_name` = #{colorName}")
    int deleteByKey(@Param("userId") String userId, @Param("colorName") String colorName);
}
