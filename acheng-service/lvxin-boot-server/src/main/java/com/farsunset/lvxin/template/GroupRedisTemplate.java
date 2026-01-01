package com.farsunset.lvxin.template;

import com.farsunset.lvxin.model.Group;
import com.farsunset.lvxin.model.proto.GroupProto;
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
public class GroupRedisTemplate extends RedisTemplate<String, Group> implements RedisSerializer<Group> {

	private final static String CACHE_PREFIX = "leChat:group_";

	@Autowired
	public GroupRedisTemplate(RedisConnectionFactory connectionFactory) {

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

	public void save(Group group) {
		String key = CACHE_PREFIX + group.getId();
		super.boundValueOps(key).set(group);
	}

	public Group get(long id) {
		String key = CACHE_PREFIX + id;
		return super.boundValueOps(key).get();
	}

	public void remove(long id) {
		String key = CACHE_PREFIX + id;
		super.delete(key);
	}

	public void saveOrRemove(long id, Group group) {
		if (group == null) {
			remove(id);
		} else {
			save(group);
		}
	}

	@Override
	public byte[] serialize(Group group) throws SerializationException {
		GroupProto.Model.Builder builder = GroupProto.Model.newBuilder();

		builder.setId(group.getId());
		builder.setName(group.getName());
		builder.setFounder(group.getFounder());
		if(group.getCategory() != null){
			builder.setCategory(group.getCategory());
		}
		if(group.getSummary() != null){
			builder.setSummary(group.getSummary());
		}
		return builder.build().toByteArray();
	}

	@Override
	public Group deserialize(byte[] bytes) throws SerializationException {

		try {
			GroupProto.Model proto = GroupProto.Model.parseFrom(bytes);
			Group group = new Group();
			group.setId(proto.getId());
			group.setName(StringUtils.trimToNull(proto.getName()));
			group.setFounder(StringUtils.trimToNull(proto.getFounder()));
			group.setSummary(StringUtils.trimToNull(proto.getSummary()));
			group.setCategory(StringUtils.trimToNull(proto.getCategory()));

			return group;

		} catch (Exception error) {
			return  null;
		}
	}
}
