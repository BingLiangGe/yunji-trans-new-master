package com.farsunset.lvxin.template;

import com.farsunset.lvxin.model.MicroApp;
import com.farsunset.lvxin.model.proto.MicroAppProto;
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

import java.util.List;

@Component
public class MicroAppRedisTemplate extends RedisTemplate<String, MicroApp> implements RedisSerializer<MicroApp> {

	private final static String CACHE_PREFIX = "leChat:micro_app_list";

	@Autowired
	public MicroAppRedisTemplate(RedisConnectionFactory connectionFactory) {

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

	public void save(List<MicroApp> list) {
		if (list.isEmpty()){
			return;
		}
		super.boundListOps(CACHE_PREFIX).leftPushAll(list.toArray(new MicroApp[0]));
	}

	public List<MicroApp> getAll() {
		long size = super.boundListOps(CACHE_PREFIX).size();
		return super.boundListOps(CACHE_PREFIX).range(0, size-1);
	}

	public void save(MicroApp microapp) {
		
		List<MicroApp> list = getAll();
		if(list == null || list.isEmpty()) {
			return;
		}
		
		int index = list.indexOf(microapp);
		if(index >= 0) {
			super.boundListOps(CACHE_PREFIX).set(index, microapp);
		}else
		{
			super.boundListOps(CACHE_PREFIX).leftPush(microapp);
		}
	}

	public Boolean delete(MicroApp app) {
		super.boundListOps(CACHE_PREFIX).remove(1, app);
		return true;
	}

	@Override
	public byte[] serialize(MicroApp app) throws SerializationException {

		MicroAppProto.Model.Builder builder = MicroAppProto.Model.newBuilder();
		builder.setId(app.getId());
		builder.setCode(app.getCode());
		builder.setName(app.getName());
		builder.setUrl(app.getUrl());
		builder.setSort(app.getSort());
		builder.setTimestamp(app.getTimestamp());
		if (app.getColor() != null){
			builder.setColor(app.getColor());
		}
		return builder.build().toByteArray();
	}

	@Override
	public MicroApp deserialize(byte[] bytes) throws SerializationException {

		try {

			MicroAppProto.Model proto = MicroAppProto.Model.parseFrom(bytes);
			MicroApp model = new MicroApp();
			model.setId(proto.getId());
			model.setName(StringUtils.trimToNull(proto.getName()));
			model.setCode(StringUtils.trimToNull(proto.getCode()));
			model.setUrl(StringUtils.trimToNull(proto.getUrl()));
			model.setColor(StringUtils.trimToNull(proto.getColor()));
			model.setSort(proto.getSort());
			model.setTimestamp(proto.getTimestamp());
			return model;

		} catch (Exception ignore) {
			return null;
		}
	}

}
