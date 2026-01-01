local CONFIG_KEY = KEYS[1]
local CONFIG_USED = KEYS[2]
local EX_KEY = KEYS[3]
local TIME = ARGV[1]
--获取配置信息
local configJson = redis.call("LPOP", CONFIG_KEY)

if(configJson == nil or configJson == '')
then
    return "null"
end

-- 将字符串转换为lua能解析的table
local config = cjson.decode(configJson)

redis.call("HSET", CONFIG_USED, config.imei, configJson)
redis.call("HSET", EX_KEY, config.imei, TIME)

return configJson