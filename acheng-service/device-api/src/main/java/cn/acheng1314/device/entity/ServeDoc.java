package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 服务文档
 */
@Data
@TableName("t_serve_doc")
public class ServeDoc implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 文档名
     */
    @TableField(value = "doc_name")
    private String docName;

    /**
     * 文档地址
     */
    @TableField(value = "doc_url")
    private String docUrl;

    /**
     * 文档描述
     */
    @TableField(value = "remark")
    private String remark;


    /**
     * 文档状态 0-可用 1-不可用
     */
    @TableField(value = "state")
    private Integer state;

    /**
     * 服务id
     */
    @TableField(value = "serve_id")
    private Integer serveId;
}
