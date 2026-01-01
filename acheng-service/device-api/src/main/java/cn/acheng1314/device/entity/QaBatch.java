package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 批次信息
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_qa_batch")
public class QaBatch extends Model<QaBatch> {

    /**
     * 批次号
     */
    @TableId(value = "batch_id", type = IdType.INPUT)
    private String batchId;

    /**
     * 工厂id
     */
    @TableField(value = "factory_id")
    private String factoryId;

    /**
     * 设备类型id
     */
    @TableField(value = "device_type_id")
    private String deviceTypeId;

    /**
     * 录入人
     */
    @TableField(value = "test_operator")
    private String testOperator;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 构建批次信息
     *
     * @param batchId
     * @param factoryId
     * @param testOperator
     * @return
     */
    public static QaBatch builder(String batchId, String factoryId, String deviceTypeId, String testOperator) {
        QaBatch qaBatch = new QaBatch();
        qaBatch.setBatchId(batchId);
        qaBatch.setFactoryId(factoryId);
        qaBatch.setDeviceTypeId(deviceTypeId);
        qaBatch.setTestOperator(testOperator);
        return qaBatch;
    }

}
