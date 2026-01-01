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
 * qa设备
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_qa_device")
public class QaDevice extends Model<QaDevice> {

    /**
     * 设备id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备BLE
     */
    @TableField(value = "ble")
    private String ble;

    /**
     * 设备ic
     */
    @TableField(value = "ic")
    private String ic;

    /**
     * 工厂id
     */
    @TableField(value = "factory_id")
    private String factoryId;

    /**
     * 批次id
     */
    @TableField(value = "batch_id")
    private String batchId;

    /**
     * 批次id
     */
    @TableField(value = "device_type_id")
    private String deviceTypeId;

    /**
     * 测试操作人
     */
    @TableField(value = "test_operator")
    private String testOperator;

    /**
     * 生产操作人
     */
    @TableField(value = "release_operator")
    private String releaseOperator;

    /**
     * 状态 -1-测试未通过，0-测试， 1-生产
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 设备bt（左）
     */
    @TableField(value = "device_bt_l")
    private String deviceBtL;

    /**
     * 设备bt（右）
     */
    @TableField(value = "device_bt_r")
    private String deviceBtR;

    /**
     * 日志
     */
    @TableField(value = "log")
    private String log;

    /**
     * 测试时间
     */
    @TableField(value = "test_create_time")
    private LocalDateTime testCreateTime;

    /**
     * 更新时间
     */
    @TableField(value = "release_create_time")
    private LocalDateTime releaseCreateTime;
}
