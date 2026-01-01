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
 * 设备类型
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_qa_device_type")
public class QaDeviceType extends Model<QaDeviceType> {

    /**
     * 批次号
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 类型名称
     */
    @TableField(value = "type_name")
    private String typeName;


    /**
     * 该设备类型拥有的的设备个数
     */
    @TableField(value = "count")
    private Integer count;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 创建时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    /**
     * 构建设备类型信息
     *
     * @param id
     * @param factoryId
     * @param typeName
     * @param count
     * @return
     */
    public static QaDeviceType builder(String id, String typeName, Integer count) {
        QaDeviceType qaBatch = new QaDeviceType();
        qaBatch.setId(id);
        qaBatch.setTypeName(typeName);
        qaBatch.setCount(count);
        return qaBatch;
    }

}
