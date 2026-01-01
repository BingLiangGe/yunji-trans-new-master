package cn.acheng1314.trans.dto.ws;

import cn.acheng1314.trans.enums.TranslationModeEnum;
import lombok.Data;

@Data
public class TTModel {

    private String data;

    private Integer fromId;

    private Integer toId;

    private String step = TranslationModeEnum.TT.name();

    public static TTModel builder(Integer fromId, Integer toId, String data) {
        TTModel tt = new TTModel();
        tt.setData(data);
        tt.setFromId(fromId);
        tt.setToId(toId);
        return tt;
    }

}
