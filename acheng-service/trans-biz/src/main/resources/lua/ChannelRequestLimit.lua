--获取渠道对应的配置map的RedisKey
local CHANNEL_ACCOUNTS_KEY = KEYS[1];
--获取渠道对应服务限流计数map的RedisKey
local CHANNEL_ACCOUNTS_LIMIT_KEY = KEYS[2]
--获取最大限流值
local LIMIT = ARGV[1];
--从redis取出渠道对应服务限流计数map
--取出的map数据结构为array 1,99,2,0,3,0 每两个arrayValue就是一组key-value
local limitArray = redis.call("HGETALL", CHANNEL_ACCOUNTS_LIMIT_KEY);

--组装成map 变成map[n][1]=k,map[n][2]=v的数据结构；
local limitMap = {};
--组装后的map的key
local x = 0;
--计数器，记录下面的for循环的次数
local i = 0;
--临时保存业务KV对象
local KV = {};
--重组limitArray变为limitMap
for k, v in pairs(limitArray) do
    i = i + 1;
    if (i % 2 == 0)
    then
        x = x + 1;
        KV[2] = v;
        limitMap[x] = KV;
        KV = {};
    else
        KV[1] = v;
    end
end
--筛选出可用的渠道key
--当channelHashKey得到值之后，不再更新channelHashKey的值，
--按照map的顺序逐步填满请求的形式
local channelHashKey;
for k, v in pairs(limitMap) do
    --channelHashKey是空的并且请求数小于限流值
    if (not channelHashKey and tonumber(v[2]) < (tonumber(LIMIT) - 1))
    then
        channelHashKey = v[1];
    end
end
--判断channelHashKey是否存在做相应服务
if (channelHashKey)
then
    --给渠道对应服务限流的请求计数+1
    redis.call("HINCRBY", CHANNEL_ACCOUNTS_LIMIT_KEY, channelHashKey, 1);
    --返回通过渠道对应配置的RedisKey + 渠道key得到的配置
    return redis.call("HGET", CHANNEL_ACCOUNTS_KEY, channelHashKey);
end
return "null";