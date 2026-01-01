package cn.acheng1314.user.service.impl;

import acheng1314.cn.exceptions.ForbiddenException;
import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.exceptions.UnauthorizedException;
import acheng1314.cn.util.EncryptUtils;
import cn.acheng1314.config.SaltConfig;
import cn.acheng1314.user.dto.UserAutoRegisterDTO;
import cn.acheng1314.user.dto.UserRegisterDTO;
import cn.acheng1314.user.entity.User;
import cn.acheng1314.user.entity.UserBackup;
import cn.acheng1314.user.mapper.UserBackupMapper;
import cn.acheng1314.user.mapper.UserMapper;
import cn.acheng1314.user.service.IUserService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.time.LocalDateTime;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private SaltConfig saltConfig;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserBackupMapper userBackupMapper;

    @Override
    public User login(String userLogin, String userPass) throws NotFoundException, UnauthorizedException, ForbiddenException {
        if (StringUtils.isEmpty(userLogin) || StringUtils.isEmpty(userPass)) {
            throw new UnauthorizedException("用户名和密码不能为空！请检查！");
        }

        User result = this.getOne(Wrappers.<User>lambdaQuery().eq(User::getMobile, userLogin));
        if (null == result) {
            throw new NotFoundException("用户未找到！");
        }

        try {
            //将大写md5转换为小写md5
            userPass = userPass.toLowerCase();
            //32位小写转换为16位小写
            if (userPass.length() == 32) {
                userPass = userPass.substring(8, 24).toLowerCase();
            }
        } catch (Exception e) {
            log.error("用户登录 -> 密码错误：用户:{},密码:{}", userLogin, userPass, e);
            throw new UnauthorizedException("密码错误！");
        }

        if (EncryptUtils.checkPwd(result.getPassword(), result.getCreateTime().toString(), userPass)) {
            throw new UnauthorizedException("用户名和密码不匹配！");
        }

        return result;
    }

    @Override
    public boolean register(UserRegisterDTO dto) throws Exception {
        User user = JSONObject.parseObject(JSONObject.toJSONString(dto), User.class);
        user.setPassword(EncryptUtils.encryptPassword(user.getPassword().toLowerCase(), saltConfig.getSalt()));
        user.setCreateTime(LocalDateTime.now());
        synchronized (UserServiceImpl.class) {
            User target = this.getOne(Wrappers.<User>lambdaQuery().eq(User::getMobile, dto.getMobile()));
            if (target == null) {
                try {
                    return this.save(user);
                } catch (Exception e) {
                    log.error("用户注册失败 => 用户:[{}]", user.getMobile());
                    throw new Exception("用户注册失败");
                }
            } else {
                throw new ForbiddenException("用户已存在");
            }
        }
    }

    @SneakyThrows
    @Override
    public User autoRegister(UserAutoRegisterDTO dto) {
        User user = JSONObject.parseObject(JSONObject.toJSONString(dto), User.class);
        user.setCreateTime(LocalDateTime.now());
        try {
            boolean result = this.save(user);
            if (result) {
                return user;
            }
            return null;
        } catch (Exception e) {
            log.error("用户注册失败 => 用户:[{}]", user.getMobile());
            throw new Exception("用户注册失败");
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public int deleteUser(Long id) throws NotFoundException {
        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getId, id));
        if (user == null) {
            throw new NotFoundException("用户不存在");
        }

        try {
            UserBackup userBackup = JSONObject.parseObject(JSONObject.toJSONString(user), UserBackup.class);
            userBackup.setId(null);
            userBackup.setUserId(user.getId());
            userBackup.setCreateTime(LocalDateTime.now());
            userBackup.setUpdateTime(null);

            int backupResult = userBackupMapper.insert(userBackup);

            if (backupResult > 0) {
                return userMapper.deleteById(id);
            }
        } catch (Exception e) {
            log.error("删除用户异常 -> {}", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }
        return 0;
    }


}
