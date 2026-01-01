package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class QaFactoryListVO implements Serializable {

    /**
     * 工厂id
     */
    private String factoryId;

    /**
     * 工厂名称
     */
    private String factoryName;


    public static QaFactoryListVO builder(String factoryId, String factoryName) {
        QaFactoryListVO qaFactoryListVO = new QaFactoryListVO();
        qaFactoryListVO.setFactoryId(factoryId);
        qaFactoryListVO.setFactoryName(factoryName);
        return qaFactoryListVO;
    }
}
