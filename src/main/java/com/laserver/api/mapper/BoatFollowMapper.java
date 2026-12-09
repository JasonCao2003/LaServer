package com.laserver.api.mapper;

import com.laserver.api.pojo.BoatFollow;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface BoatFollowMapper {

    @Select("SELECT `user_id`, `creator`, `nickname`, `last_modified` FROM `boat_follow` WHERE `user_id` = #{userId} AND `creator` = #{creator}")
    BoatFollow selectByKey(@Param("userId") String userId, @Param("creator") String creator);

    @Insert("INSERT INTO `boat_follow` (`user_id`, `creator`, `nickname`, `last_modified`) VALUES (#{userId}, #{creator}, #{nickname}, #{lastModified})")
    int insert(BoatFollow row);

    @Update("UPDATE `boat_follow` SET `nickname` = #{nickname}, `last_modified` = #{lastModified} WHERE `user_id` = #{userId} AND `creator` = #{creator}")
    int updateByKey(BoatFollow row);

    @Delete("DELETE FROM `boat_follow` WHERE `user_id` = #{userId} AND `creator` = #{creator}")
    int deleteByKey(@Param("userId") String userId, @Param("creator") String creator);
}
