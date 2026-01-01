package cn.acheng1314.system.vo;

import cn.acheng1314.system.entity.SysAdminUser;
import lombok.Data;

import java.io.Serializable;

@Data
public class AdminUserInfoVO implements Serializable {
    private SysAdminUser sysAdminUser;
}
