package cn.acheng1314.trans.vo;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransAsyncDocSubTaskVO extends Model<TransAsyncDocSubTaskVO> {

    private String id;

    /**
     * 转写任务编号
     */
    private String taskNo;

    /**
     * 翻译失败的状态描述
     */
    private String msg;


    private LocalDateTime createTime;

    /**
     * 公网url
     */
    private String url;

    /**
     * 文件大小
     */
    private BigDecimal fileSize;

    /**
     * 翻译状态：FAIL-翻译失败，DOING-翻译中，SUCCESS-翻译完成
     */
    private String status;

    /**
     * 语言id
     */
    private Integer langId;
}
