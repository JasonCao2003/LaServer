package com.laserver.api.mapper;

import com.laserver.api.pojo.ItemDye;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ItemDyeMapper {

    @Select("SELECT `user_id`, `unlock_name`, `upgrade_dye`, `created_at`, `updated_at` FROM `item_dye` WHERE `user_id` = #{userId}")
    List<ItemDye> selectByUserId(@Param("userId") String userId);

    @Select("SELECT `user_id`, `unlock_name`, `upgrade_dye`, `created_at`, `updated_at` FROM `item_dye` WHERE `user_id` = #{userId} AND `unlock_name` = #{unlockName}")
    ItemDye selectByKey(@Param("userId") String userId, @Param("unlockName") String unlockName);

    @Insert("INSERT INTO `item_dye` (`user_id`, `unlock_name`, `upgrade_dye`, `created_at`, `updated_at`) VALUES (#{userId}, #{unlockName}, #{upgradeDye}, #{createdAt}, #{updatedAt})")
    int insert(ItemDye row);

    @Update("UPDATE `item_dye` SET `upgrade_dye` = #{upgradeDye}, `created_at` = #{createdAt}, `updated_at` = #{updatedAt} WHERE `user_id` = #{userId} AND `unlock_name` = #{unlockName}")
    int updateByKey(ItemDye row);

    @Delete("DELETE FROM `item_dye` WHERE `user_id` = #{userId} AND `unlock_name` = #{unlockName}")
    int deleteByKey(@Param("userId") String userId, @Param("unlockName") String unlockName);
}
