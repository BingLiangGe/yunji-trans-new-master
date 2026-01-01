package cn.acheng1314.trans.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "bean")
public class AsyncTransferItemVO {

    /**
     * {
     *   "crateTime": 5,  该句话说的时间
     *   "from": 122,   源文 ID
     *   "fromText": "同声传译，发送数据翻译数据测试翻译",
     *   "interval": 1598508452358,  创建时间
     *   "to": 26,  译文ID
     *   "toText": "Simultaneous interpretation, sending data translation data test translation",
     *   "type": 1,
     *   "uuid": "1598508452358"   唯一标识
     * }
     */

    /**
     * 音频开始时间
     */
    @XmlElement(name = "createTime")
    private Long createTime;

    /**
     * 音频源语言
     */
    @XmlElement(name = "from")
    private Integer from;

    /**
     * 音频目标语言
     */
    @XmlElement(name = "to")
    private Integer to;

    /**
     * 原文
     */
    @XmlElement(name = "fromText")
    private String fromText;

    /**
     * 译文
     */
    @XmlElement(name = "toText")
    private String toText;

    /**
     * 创建时间
     */
    @XmlElement(name = "interval")
    private Long interval;

    /**
     * 类型
     */
    @XmlElement(name = "type")
    private Integer type =  1;

    /**
     * 唯一标识
     */
    @XmlElement(name = "uuid")
    private String uuid;
}
