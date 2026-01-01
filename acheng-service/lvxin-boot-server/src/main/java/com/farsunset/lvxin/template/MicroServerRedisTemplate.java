package com.farsunset.lvxin.template;

import com.farsunset.lvxin.model.MicroServer;
import com.farsunset.lvxin.model.proto.MicroServerProto;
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
public class MicroServerRedisTemplate extends RedisTemplate<String, MicroServer>
		implements RedisSerializer<MicroServer> {

	private final static String CACHE_PREFIX = "leChat:micro_server_";

	@Autowired
	public MicroServerRedisTemplate(RedisConnectionFactory connectionFactory) {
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

	public void save(MicroServer account) {
		String key = CACHE_PREFIX + account.getAccount().toLowerCase();
		super.boundValueOps(key).set(account);
	}

	public MicroServer get(String account) {
		String key = CACHE_PREFIX + account.toLowerCase();
		return super.boundValueOps(key).get();
	}

	public void remove(String account) {
		String key = CACHE_PREFIX + account.toLowerCase();
		super.delete(key);
	}

	public void saveOrRemove(String account, MicroServer model) {
		if (model == null) {
			remove(account);
		} else {
			save(model);
		}
	}

	@Override
	public byte[] serialize(MicroServer server) throws SerializationException {
		MicroServerProto.Model.Builder builder = MicroServerProto.Model.newBuilder();

		builder.setId(server.getId());
		builder.setAccount(server.getAccount());
		builder.setName(server.getName());
		builder.setTimestamp(server.getTimestamp());
		if (server.getDescription() != null) {
			builder.setDescription(server.getDescription());
		}
		if (server.getUrl() != null) {
			builder.setUrl(server.getUrl());
		}
		if (server.getWebsite() != null) {
			builder.setWebsite(server.getWebsite());
		}
		if (server.getGreet() != null) {
			builder.setGreet(server.getGreet());
		}
		if (server.getState() != null) {
			builder.setState(server.getState());
		}

		return builder.build().toByteArray();
	}

	@Override
	public MicroServer deserialize(byte[] bytes) throws SerializationException {

		try {
			MicroServerProto.Model proto = MicroServerProto.Model.parseFrom(bytes);
			MicroServer server = new MicroServer();
			server.setId(proto.getId());
			server.setAccount(StringUtils.trimToNull(proto.getAccount()));
			server.setName(StringUtils.trimToNull(proto.getName()));
			server.setUrl(StringUtils.trimToNull(proto.getUrl()));
			server.setDescription(StringUtils.trimToNull(proto.getDescription()));
			server.setGreet(StringUtils.trimToNull(proto.getGreet()));
			server.setWebsite(StringUtils.trimToNull(proto.getWebsite()));
			server.setState(StringUtils.trimToNull(proto.getState()));
			server.setTimestamp(proto.getTimestamp());
			return server;

		} catch (Exception ignore) {
			return null;
		}
	}

}
