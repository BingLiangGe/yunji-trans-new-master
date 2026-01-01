local key=KEYS[1]
local sum=0 local
z=redis.call('ZRANGE', key, 0, -1,'WITHSCORES')
for i=2, #z,2
do
sum=sum+z[i]
end
return sum