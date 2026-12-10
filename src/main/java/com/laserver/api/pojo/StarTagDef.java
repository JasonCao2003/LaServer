package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`star_tag_def`")
public class StarTagDef {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String name;
    private String sku;
    private String part;
    private String consumableName;
    private String groupName;
    private String batches;
    private String canLinkWith;
    private LocalDateTime createdAt;
}
