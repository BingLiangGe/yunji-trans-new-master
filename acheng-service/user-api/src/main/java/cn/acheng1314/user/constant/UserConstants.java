package cn.acheng1314.user.constant;

public interface UserConstants {

    String DEFAULT_PASSWORD = "areyouok?123456";

    //默认账号名前缀
    String DEFAULT_NAME_PREFIX = "yunji_";

    //注册钱包锁
    String REGISTER_WALLET_LOCK_CACHE = "user:wallet:lock:";

    //网盘消费锁
    String CONSUME_DISK_LOCK_CACHE = "user:disk:consume:lock:u:%s:r:%s";

    //网盘创建锁
    String REGISTER_DISK_LOCK_CACHE = "user:disk:register:lock:u:%s:r:%s";
}
