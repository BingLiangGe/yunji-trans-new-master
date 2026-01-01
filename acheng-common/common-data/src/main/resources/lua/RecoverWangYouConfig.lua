local CONFIG_KEY = KEYS[1]
local USED_CONFIG_KEY = KEYS[2]
local EX_KEY = KEYS[3]
local IMEIS = KEYS[4]
local imeisJson = cjson.decode(IMEIS)

-- 批量回收
for i in pairs(imeisJson) do
        local config = redis.call("HGET", USED_CONFIG_KEY, imeisJson[i])
        if(config)
            then
                -- 从已使用中移除
                redis.call("HDEL", USED_CONFIG_KEY, imeisJson[i])
                redis.call("HDEL", EX_KEY, imeisJson[i])
                redis.call("RPUSH", CONFIG_KEY, config)
            end
end