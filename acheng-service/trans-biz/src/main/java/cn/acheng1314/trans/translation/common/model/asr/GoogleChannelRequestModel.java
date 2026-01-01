package cn.acheng1314.trans.translation.common.model.asr;

import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/21
 */
@Data
public class GoogleChannelRequestModel implements Serializable {

    private String langCode;

    private byte[] voice;


}
