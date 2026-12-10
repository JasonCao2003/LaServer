package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`constellation_friend_page`")
public class ConstellationFriendPage {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private Long pageIndex;
    private String friendId;
    private Long constellationNodeIndex;
    private Long createdAt;
    private Long updatedAt;
}
