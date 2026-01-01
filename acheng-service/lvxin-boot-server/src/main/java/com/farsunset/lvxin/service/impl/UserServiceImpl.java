/*
 * Copyright 2013-2019 Xia Jun(3979434@qq.com).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 ***************************************************************************************
 *                                                                                     *
 *                        Website : http://www.farsunset.com                           *
 *                                                                                     *
 ***************************************************************************************
 */
package com.farsunset.lvxin.service.impl;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import com.farsunset.lvxin.cim.push.DefaultMessagePusher;
import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.model.User;
import com.farsunset.lvxin.repository.MessageRepository;
import com.farsunset.lvxin.repository.SubscriberRepository;
import com.farsunset.lvxin.repository.UserRepository;
import com.farsunset.lvxin.repository.specification.UserSpecification;
import com.farsunset.lvxin.service.GroupService;
import com.farsunset.lvxin.service.MomentService;
import com.farsunset.lvxin.service.UserService;
import com.farsunset.lvxin.template.UserRedisTemplate;
import com.farsunset.lvxin.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Service
public class UserServiceImpl implements UserService {
    @Resource
    private UserRepository userRepository;

    @Resource
    private MomentService momentService;

    @Resource
    private GroupService groupService;

    @Resource
    private MessageRepository messageRepository;

//	@Resource
//	private SQLiteDatabaseService<User,String> sqLiteDatabaseService;

    @Resource
    private UserRedisTemplate userRedisTemplate;

    @Resource
    private DefaultMessagePusher defaultMessagePusher;

    @Resource
    private SubscriberRepository subscriberRepository;

    @Autowired
    private RemoteRegionApi regionApi;

    @Override
    public List<User> getAll() {
        return userRepository.findAll();
    }

    @Override
    public User get(String account) {

        User user = userRedisTemplate.get(account);

        if (user == null) {
            user = userRepository.findOne(account);
            userRedisTemplate.saveOrRemove(account, user);
        }

        return user;
    }


    @Override
    public void update(User user) {
        userRepository.saveAndFlush(user);
        userRedisTemplate.save(user);
//		sqLiteDatabaseService.update(user);
    }


    @Override
    public void updateQuietly(User user) {
        userRepository.saveAndFlush(user);
        userRedisTemplate.save(user);
    }


    @Override
    public void save(User user) {
        user.setState(User.STATE_NORMAL);
        user.setTimestamp(System.currentTimeMillis());

        ResponseWrap<Region> regionWrap = regionApi.getRegion(new GetRegionDTO(user.getCode()));

        if (HttpStatus.OK.value() == regionWrap.getCode()) {
            user.setCode(regionWrap.getData().getId());
            user.setIsCompany(regionWrap.getData().getIsCompany());
            user.setCanAddAll(regionWrap.getData().getCanAddAll());
        } else {
            user.setIsCompany(Boolean.FALSE);
            user.setCanAddAll(Boolean.FALSE);
        }
        userRepository.save(user);
        userRedisTemplate.save(user);

//		sqLiteDatabaseService.add(user);
    }


    @Override
    public void delete(String account) {

        /*
         *！！！重操作删除用户
         *1删除该用户朋友圈发布相关的数据
         *2删除公众号订阅记录
         *3删除群相关记录，解散创建的群，退出加入的群
         *4删除本地sqLite文件中的记录，通知客户端更新
         */

        momentService.deleteBatch(account);
        subscriberRepository.deleteByAccount(account);
        groupService.delete(account);
//		sqLiteDatabaseService.delete(account);

        userRepository.delete(account);

        userRedisTemplate.remove(account);

        notifyForceOfflineMessage(account, User.STATE_DISABLE);
    }

    @Override
    public boolean isExist(String account) {
        return userRepository.count(account) > 0;
    }

    @Override
    public void saveAll(List<User> list) {
        userRepository.saveAll(list);
//		sqLiteDatabaseService.createDatabaseNotify();
    }


    @Override
    public void updateState(String account, String state) {

        User target = get(account);
        target.setState(state);
        userRepository.saveAndFlush(target);
        userRedisTemplate.save(target);

        notifyForceOfflineMessage(account, state);
    }

    /**
     * 根据code查询用户列表
     *
     * @param code
     * @return
     */
    @Override
    public List<User> getUserListByCode(Integer code) {
        return userRepository.getUserListByCode(code);
    }

    /**
     * 查询好友用户信息
     *
     * @param friendAccount
     * @return
     */
    @Override
    public User queryFriendUserByAccount(String friendAccount) {
        return userRepository.queryFriendUserByAccount(friendAccount);
    }

    @Override
    public int countOrganizationMember(String code) {
        return userRepository.countByCode(code);
    }

    @Override
    public Page<User> queryPage(User model, Pageable pageable) {

        return this.userRepository.findAll(UserSpecification.of(model), pageable);
    }


    private void notifyForceOfflineMessage(String account, String state) {

        messageRepository.deleteByReceiverAndAction(account, Constants.MessageAction.ACTION_444);

        if (Objects.equals(state, User.STATE_DISABLE)) {
            Message message = new Message();
            message.setSender(Constants.SYSTEM);
            message.setAction(Constants.MessageAction.ACTION_444);
            message.setReceiver(account);
            defaultMessagePusher.push(message);
        }
    }

    @Override
    public List<User> getUserList(List<String> accounts) {
        return userRepository.findAllByAcctounts(accounts);
    }
}
