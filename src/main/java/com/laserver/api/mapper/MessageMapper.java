package com.laserver.api.mapper;

import com.laserver.api.pojo.Message;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface MessageMapper {

    @Select("SELECT `id`, `user_id`, `received_at`, `created_at`, `updated_at` FROM `message` WHERE `id` = #{id} AND `user_id` = #{userId}")
    Message selectByKey(@Param("id") String id, @Param("userId") String userId);

    @Insert("INSERT INTO `message` (`id`, `user_id`, `received_at`, `created_at`, `updated_at`) VALUES (#{id}, #{userId}, #{receivedAt}, #{createdAt}, #{updatedAt})")
    int insert(Message row);

    @Update("UPDATE `message` SET `received_at` = #{receivedAt}, `created_at` = #{createdAt}, `updated_at` = #{updatedAt} WHERE `id` = #{id} AND `user_id` = #{userId}")
    int updateByKey(Message row);

    @Delete("DELETE FROM `message` WHERE `id` = #{id} AND `user_id` = #{userId}")
    int deleteByKey(@Param("id") String id, @Param("userId") String userId);
}
