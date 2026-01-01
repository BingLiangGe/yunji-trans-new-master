package com.farsunset.lvxin.repository;

import com.farsunset.lvxin.model.UserFriendApply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface UserFriendApplyRepository extends JpaRepository<UserFriendApply, String> {

    @Query("from UserFriendApply where applyAcct = ?1 order by timestamp desc ")
    List<UserFriendApply> findAddFriend(String account);

    @Query("from UserFriendApply where friendAcct = ?1 order by timestamp desc ")
    List<UserFriendApply> findApplyFriend(String account);

    @Modifying
    @Query("UPDATE UserFriendApply a SET a.status = ?2 where a.id = ?1")
    void updateApplyStatus(String id, Integer status);

    @Query("from UserFriendApply where id = ?1")
    UserFriendApply getFriendById(String applyId);

    @Query(nativeQuery = true, value = "select id,apply_acct,friend_acct,status,timestamp from t_user_friend_apply where apply_acct = ?2 and friend_acct = ?1 and status = ?3 order by timestamp desc limit 1")
    UserFriendApply queryFriendApplyWithStatus(String friendAccount, String account, int status);

    @Query(nativeQuery = true, value = "select id,apply_acct,friend_acct,status,timestamp from t_user_friend_apply where apply_acct = ?1 and friend_acct = ?2 order by timestamp desc limit 1")
    UserFriendApply queryFriendApply(String account, String friendAccount);
}
