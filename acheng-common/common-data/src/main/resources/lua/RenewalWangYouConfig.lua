local EX_KEY = KEYS[1]
local IMEIS = KEYS[2]
local EXPIRE_TIME = ARGV[2]

local imeis = cjson.decode(IMEIS)

for i in pairs(imeis) do
    redis.call("HSET", EX_KEY, imeis[i], EXPIRE_TIME)
end
