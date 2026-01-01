package cn.acheng1314.system.vo;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel("用户返回信息包装")
public class AdminUserVO extends Model<AdminUserVO> {

    private Long id;

    private String username;

    private String nickname;

    private Integer sex;

    private String mobile;

    private String department;

    private String jobTitle;

    private String email;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Boolean enabled;

}
