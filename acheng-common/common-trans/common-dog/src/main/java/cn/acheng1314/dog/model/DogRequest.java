package cn.acheng1314.dog.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DogRequest {

    private String appKey;

    private String privateKey;

    //文件名
    private String fileName;

    //源语言
    private String from;

    //目标语言
    private String to;

    //随机字符串
    private String nonceStr;

    //翻译流水号
    private String tid;


    private byte[] file;

    //2：翻译后的pdf文件，支持格式：word、pdf、img。
    //3：翻译后的word文件（支持格式：word、pdf)；ppt文件（支持格式：img、ppt）；excel文件（支持格式：excel）
    private Integer dtype;

}
