package com.farsunset.lvxin.template;

import com.farsunset.lvxin.model.User;
import com.farsunset.lvxin.model.proto.UserProto;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.DefaultStringRedisConnection;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.stereotype.Component;

@Component
public class UserRedisTemplate extends RedisTemplate<String, User> implements RedisSerializer<User> {

    private final static String CACHE_PREFIX = "leChat:user_";

    @Autowired
    public UserRedisTemplate(RedisConnectionFactory connectionFactory) {
        StringRedisSerializer stringSerializer = new StringRedisSerializer();

        setKeySerializer(stringSerializer);
        setHashKeySerializer(stringSerializer);

        setValueSerializer(this);
        setHashValueSerializer(this);
        setConnectionFactory(connectionFactory);
        afterPropertiesSet();
    }

    @Override
    protected RedisConnection preProcessConnection(RedisConnection connection, boolean existingConnection) {
        return new DefaultStringRedisConnection(connection);
    }

    public void save(User user) {
        String key = CACHE_PREFIX + user.getAccount().toLowerCase();
        super.boundValueOps(key).set(user);
    }

    public User get(String account) {
        String key = CACHE_PREFIX + account.toLowerCase();
        return super.boundValueOps(key).get();
    }

    public void remove(String account) {
        String key = CACHE_PREFIX + account.toLowerCase();
        super.delete(key);
    }

    public void saveOrRemove(String account, User user) {
        if (user == null) {
            remove(account);
        } else {
            save(user);
        }
    }

    @Override
    public byte[] serialize(User user) throws SerializationException {
        UserProto.Model.Builder builder = UserProto.Model.newBuilder();

        builder.setId(user.getId());
        builder.setAccount(user.getAccount());
        builder.setPassword(user.getPassword());
        builder.setName(user.getName());
        builder.setState(user.getState());
        builder.setTimestamp(user.getTimestamp());
        builder.setIsCompany(user.getIsCompany());
        builder.setCanAddAll(user.getCanAddAll());
        builder.setTbSuffix(user.getTbSuffix());

        if (user.getTelephone() != null) {
            builder.setTelephone(user.getTelephone());
        }
        if (user.getCode() != null) {
            builder.setCode(user.getCode().toString());
        }
        if (user.getEmail() != null) {
            builder.setEmail(user.getEmail());
        }
        if (user.getGrade() != null) {
            builder.setGrade(user.getGrade());
        }
        if (user.getGender() != null) {
            builder.setGender(user.getGender());
        }
        if (user.getFeature() != null) {
            builder.setFeature(user.getFeature());
        }
        if (user.getMotto() != null) {
            builder.setMotto(user.getMotto());
        }

        return builder.build().toByteArray();
    }

    @Override
    public User deserialize(byte[] bytes) throws SerializationException {

        try {
            UserProto.Model proto = UserProto.Model.parseFrom(bytes);
            User user = new User();
            user.setId(proto.getId());
            user.setAccount(StringUtils.trimToNull(proto.getAccount()));
            user.setName(StringUtils.trimToNull(proto.getName()));
            user.setTelephone(StringUtils.trimToNull(proto.getTelephone()));
            user.setPassword(StringUtils.trimToNull(proto.getPassword()));
            user.setEmail(StringUtils.trimToNull(proto.getEmail()));
            user.setGender(proto.getGender());
            user.setMotto(StringUtils.trimToNull(proto.getMotto()));
            user.setFeature(StringUtils.trimToNull(proto.getFeature()));
            user.setGrade(proto.getGrade());
            user.setState(StringUtils.trimToNull(proto.getState()));
            user.setTimestamp(proto.getTimestamp());
            user.setIsCompany(proto.getIsCompany());
            user.setCanAddAll(proto.getCanAddAll());
            user.setTbSuffix(proto.getTbSuffix());

            String userCodeStr = StringUtils.trimToNull(proto.getCode());
            if (null != userCodeStr)
                user.setCode(new Integer(userCodeStr));

            return user;

        } catch (Exception error) {
            return null;
        }
    }

}
