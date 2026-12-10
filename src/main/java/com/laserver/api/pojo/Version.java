package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`version`")
public class Version {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private Long version;
}
