package cn.acheng1314.user.service;

import acheng1314.cn.exceptions.ForbiddenException;
import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.exceptions.UnauthorizedException;
import cn.acheng1314.user.dto.UserAutoRegisterDTO;
import cn.acheng1314.user.dto.UserRegisterDTO;
import cn.acheng1314.user.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IUserService extends IService<User> {

    User login(String userLogin, String userPass) throws NotFoundException, UnauthorizedException, ForbiddenException;

    boolean register(UserRegisterDTO dto) throws Exception;

    int deleteUser(Long id) throws NotFoundException;

    User autoRegister(UserAutoRegisterDTO dto);
}
