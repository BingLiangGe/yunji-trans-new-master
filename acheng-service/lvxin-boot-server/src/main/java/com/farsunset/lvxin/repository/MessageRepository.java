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
package com.farsunset.lvxin.repository;

import com.farsunset.lvxin.model.Message;
import com.farsunset.lvxin.util.Constants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface MessageRepository extends JpaRepository<Message, Long> {

    Page<Message> findAll(Specification<Message> sp, Pageable pageable);

    List<Message> findAll(Specification<Message> sp, Sort sort);

    @Modifying
    @Query("update Message set  state=?2  where id= ?1")
    void updateState(Long id, String state);


    @Modifying
    @Query("update Message set  state='" + Message.STATE_RECEIVED + "' where state='" + Message.STATE_NOT_RECEIVED + "' and receiver=?1")
    void updateBatchReceived(String account);

    @Modifying
    @Query("update Message set state='" + Message.STATE_RECEIVED + "' where state='" + Message.STATE_NOT_RECEIVED + "' and receiver=(:account) and id in (:messageIds)")
    void batchReceiveByIds(@Param("messageIds") List<String> messageIds, @Param("account") String account);

    @Modifying
    @Query("update Message set state='" + Message.STATE_RECEIVED + "' where state='" + Message.STATE_NOT_RECEIVED + "' and receiver=(:account) and sender = (:friend)")
    void batchReceiveByUser(@Param("account") String account, @Param("friend") String friend);

    @Modifying
    @Query("update Message set state='" + Message.STATE_RECEIVED + "' where state= '" + Message.STATE_NOT_RECEIVED + "' and  action in('" + Constants.MessageAction.ACTION_1 + "','" + Constants.MessageAction.ACTION_3
            + "') and receiver = (:account) and sender = (:groupId)")
    void batchReceiveByGroup(@Param("account") String account, @Param("groupId") String groupId);

    @Modifying
    @Query("delete from Message where (action like '1__' or action like '2__' or action like '3__' or  action like '4__' or action like '5__') and state ='" + Message.STATE_NOT_RECEIVED + "'")
    void deleteObsoleted();


    @Modifying
    @Query("delete from Message where ( sender=?2 and action = '" + Constants.MessageAction.ACTION_3
            + "' and receiver in( ?1 )) or ( sender in(?1) and action ='" + Constants.MessageAction.ACTION_1
            + "' and receiver =?2)")
    void deleteGroupMessage(List<String> list, String id);


    @Modifying
    @Query("delete from Message where ( sender=?2 and action = '" + Constants.MessageAction.ACTION_3
            + "' and receiver = ?1) or (sender = ?1 and action ='" + Constants.MessageAction.ACTION_1
            + "' and receiver = ?2)")
    void deleteGroupMessage(String account, String id);


    @Modifying
    @Query("delete from Message where ( sender=?1 and action = '" + Constants.MessageAction.ACTION_3 + "') or ( action ='" + Constants.MessageAction.ACTION_3 + "' and receiver =?1)")
    void deleteGroupMessage(String id);


    @Modifying
    @Query("delete from Message where  receiver = ?1  and action = ?2")
    void deleteByReceiverAndAction(String receiver, String action);


    @Modifying
    @Query("delete from Message where  sender = ?1  and action = ?2")
    void deleteBySenderAndAction(String sender, String action);


    @Modifying
    @Query("delete from Message where  content = ?2 and sender = ?1  and action = ?3")
    void delete(String sender, String content, String action);

    @Modifying
    @Query("delete from Message where  sender = ?1  and receiver = ?2 and extra = ?3 and action in ('" + Constants.MessageAction.ACTION_501 + "','" + Constants.MessageAction.ACTION_502 + "')")
    void deleteCommentRemind(String sender, String receiver, String commentId);

    @Modifying
    @Query("delete from Message where  sender = ?1  and receiver = ?2 and action = " + Constants.MessageAction.ACTION_0)
    void deleteUserMessage(String sender, String receiver);

    @Modifying
    @Query("delete from Message where  (sender = ?1  or receiver = ?1) and action in(?2)")
    void clearAll(String account, List<String> action);
}
