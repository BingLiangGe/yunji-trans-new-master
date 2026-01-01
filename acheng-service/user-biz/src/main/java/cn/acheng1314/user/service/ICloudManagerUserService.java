package cn.acheng1314.user.service;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.CloudManagerUserDTO;
import cn.acheng1314.user.dto.CloudManagerUserModifyMobileDTO;
import cn.acheng1314.user.dto.CloudManagerUserModifyPasswordDTO;
import cn.acheng1314.user.dto.CloudManagerUserPageDTO;
import cn.acheng1314.user.entity.CloudManagerUser;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ICloudManagerUserService extends IService<CloudManagerUser> {

    ResponseWrap<CloudManagerUser> login(CloudManagerUserDTO dto);

    CloudManagerUser getByUserAccount(CloudManagerUserDTO dto);

    boolean modifyPasswordByCode(CloudManagerUserModifyPasswordDTO dto);

    void modifyUserAccount(CloudManagerUserModifyMobileDTO dto) throws ValidFailedException;

    PageVo<CloudManagerUser> getPage(CloudManagerUserPageDTO dto);

    void resetPassword(CloudManagerUserModifyPasswordDTO dto);

}
