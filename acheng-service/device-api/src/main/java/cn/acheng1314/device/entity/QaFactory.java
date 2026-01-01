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
 * qa工厂
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_qa_factory")
public class QaFactory extends Model<QaFactory> {

    /**
     * 工厂代码
     */
    @TableId(value = "factory_id", type = IdType.INPUT)
    private String factoryId;

    /**
     * 工厂名称
     */
    @TableField(value = "factory_name")
    private String factoryName;

    /**
     * 工厂地址
     */
    @TableField(value = "factory_address")
    private String factoryAddress;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    /**
     * 构建工厂实体
     *
     * @param factoryId
     * @param factoryName
     * @param factoryAddress
     * @return
     */
    public static QaFactory builder(String factoryId, String factoryName, String factoryAddress) {
        QaFactory qaFactory = new QaFactory();
        qaFactory.setFactoryId(factoryId);
        qaFactory.setFactoryName(factoryName);
        qaFactory.setFactoryAddress(factoryAddress);
        return qaFactory;
    }

}
