local KEY = KEYS[1]
local SCORE = KEYS[2]

local redisScore = redis.call("GET", KEY)

if(not redisScore)
then redis.call("SET", KEY, SCORE)
else
     redis.call("SET", KEY, redisScore + SCORE)
end