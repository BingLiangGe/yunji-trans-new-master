package cn.acheng1314.im.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class OutGroupDTO implements Serializable {
    private String userId;          //用户id
    private String groupId;         //群id
}
