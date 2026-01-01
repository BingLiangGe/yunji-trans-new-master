package cn.acheng1314.im.dto;

import lombok.Data;

@Data
public class TransferableGroupDTO {
    private String userId;      //转让人id
    private String groupId;     //群id
    private String acceptId;    //接受人id
}
