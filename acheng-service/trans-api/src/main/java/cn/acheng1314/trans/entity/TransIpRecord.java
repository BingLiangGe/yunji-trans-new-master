package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_trans_ip_record")
public class TransIpRecord extends Model<TransIpRecord> {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(value = "ip")
    private String ip;

    @TableField(value = "type")
    private Integer type;

    @TableField(value = "country_code")
    private String code;

    @TableField(value = "country")
    private String country;

    @TableField(value = "prov")
    private String prov;

    @TableField(value = "city")
    private String city;

    /**
     * 纬度
     */
    @TableField(value = "lat")
    private String lat;

    /**
     * 经度
     */
    @TableField(value = "lon")
    private String lon;

    @TableField(value = "device_tag")
    private String deviceTag;

    @TableField(value = "region_id")
    private Integer regionId;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    public TransIpRecord() {
        super();
    }

    public TransIpRecord(String ip, Integer type) {
        this.ip = ip;
        this.type = type;
    }
}
