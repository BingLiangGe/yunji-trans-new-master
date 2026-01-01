package cn.acheng1314.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("sys_admin_role")
public class SysAdminRole implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "admin_id", type = IdType.INPUT)
    private Integer adminId;

    /**
     * role表id数组
     */
    @TableField("role_id")
    private String roleId;

    /**
     * 扩展权限id数组
     */
    @TableField("extend_permission_id")
    private String extendPermissionId;
}
