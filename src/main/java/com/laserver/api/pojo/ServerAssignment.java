package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`server_assignment`")
public class ServerAssignment {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String serverUri;
    private Long moveTs;
    private String signature;
    private String sig;
    private Boolean psOnly;
    private Long platformFilter;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
