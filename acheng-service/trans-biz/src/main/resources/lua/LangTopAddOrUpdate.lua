-- 国家key
local COUNTRY_KEY = KEYS[1]
-- 省份key
local PROVINCE_KEY = KEYS[2]
-- 语言key
local LANG_KEY = KEYS[3]
-- 国家使用语言排行榜
local COUNTRY_TOP_KEY = KEYS[4]
-- 国家code
local COUNTRY_CODE = KEYS[5]
-- 临时语言列表
local langList = {}
-- 临时数组
local KV = {}
-- 记录是否拥有当前语言
local hasLang = false

local countryMap = redis.call("HGET", COUNTRY_KEY, PROVINCE_KEY)

print(countryMap)
if(countryMap)
then
    --找到对应语言，如果语言存在则分数+1
    countryMap = cjson.decode(countryMap)
    for i = 1, table.getn(countryMap) do
        if( countryMap[i][1] == LANG_KEY)
        then
            print(countryMap[i][LANG_KEY])
            countryMap[i][2] = countryMap[i][2] + 1
            hasLang = true
        end
    end
else
    --初始化数据
    langList[1] = LANG_KEY
    langList[2] = 1
    countryMap = {}
    table.insert(countryMap, langList)
    hasLang = true
end

if(not hasLang)
then
    langList[1] = LANG_KEY
    langList[2] = 1
    table.insert(countryMap, langList)
end
-- 记录国家语言使用排行榜
redis.call("ZINCRBY", COUNTRY_TOP_KEY, 1, COUNTRY_CODE)
-- 记录国家内省份语言使用次数
redis.call("HSET", COUNTRY_KEY, PROVINCE_KEY, cjson.encode(countryMap))