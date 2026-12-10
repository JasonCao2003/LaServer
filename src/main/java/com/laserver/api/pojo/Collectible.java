package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`collectible`")
public class Collectible {

    @TableId(value = "`row_id`", type = IdType.AUTO)
    private Long rowId;
    private String id;
    private String userId;
    private Boolean used;
    private Boolean candleSpace;
    private Boolean carrying;
    private Long level;
    private Long permanentLevel;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
