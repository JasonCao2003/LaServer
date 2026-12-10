package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`user_data`")
public class UserData {

    @TableId(value = "`user_id`", type = IdType.INPUT)
    private String userId;
    private String data;
    private Long dataTime;
    private Long dataVersion;
    private Long updatedAt;
}
