package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`boat_follow`")
public class BoatFollow {

    private String userId;
    private String creator;
    private String nickname;
    private String lastModified;
}
