
-- 设备类型增加code
ALTER TABLE `t_device_type`
ADD COLUMN `code` varchar(8) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '类型code' AFTER `remark`,
ADD COLUMN `img_url` varchar(128) NULL COMMENT '设备图片' AFTER `code`,
DROP PRIMARY KEY,
ADD PRIMARY KEY (`id`) USING BTREE;

--文件表阿里云文件夹可以为空
ALTER TABLE `t_trans_cloud_file`
MODIFY COLUMN `oss_folder` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '音频oss文件夹' AFTER `oss_url`,
MODIFY COLUMN `oss_key` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '音频oss的key' AFTER `oss_folder`;


-- ----------------------------
-- Table structure for t_cloud_manager_banner
-- ----------------------------
DROP TABLE IF EXISTS `t_cloud_manager_banner`;
CREATE TABLE `t_cloud_manager_banner` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `device_type_id` int(11) DEFAULT NULL COMMENT '设备类型',
  `region_id` bigint(11) DEFAULT NULL COMMENT '渠道id',
  `img_url` varchar(128) DEFAULT NULL COMMENT '广告图',
  `api_url` varchar(128) DEFAULT NULL COMMENT '访问地址',
  `type` varchar(8) DEFAULT NULL COMMENT 'banner类型 VIP:会员页面 INDEX:首页',
  `sort` int(8) DEFAULT NULL COMMENT '排序值 从低到高',
  `action` varchar(8) DEFAULT NULL COMMENT '前段标示 ac:activit web:网页',
  `ext` text COMMENT '扩展字段 json',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='云管家广告轮播图';

-- ----------------------------
-- Table structure for t_device_push_msg
-- ----------------------------
DROP TABLE IF EXISTS `t_device_push_msg`;
CREATE TABLE `t_device_push_msg` (
  `id` bigint(11) NOT NULL AUTO_INCREMENT,
  `device_tag` varchar(64) DEFAULT NULL COMMENT '设备标示',
  `region_id` int(11) DEFAULT NULL COMMENT '渠道id',
  `device_type_id` int(11) DEFAULT NULL COMMENT '设备类型id',
  `title` varchar(128) DEFAULT NULL COMMENT '标题',
  `text` text COMMENT '内容',
  `status` tinyint(2) DEFAULT '0' COMMENT '状态 0:未读 1:已读',
  `img_url` varchar(256) DEFAULT NULL COMMENT '图片地址',
  `business_type` varchar(16) DEFAULT NULL COMMENT '业务类型',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='系统记录推送表';

-- ----------------------------
-- Table structure for t_trans_vip_user_info
-- ----------------------------
DROP TABLE IF EXISTS `t_trans_vip_user_info`;
CREATE TABLE `t_trans_vip_user_info` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `device_tag` varchar(64) DEFAULT NULL COMMENT '设备号',
  `vip_id` int(11) DEFAULT NULL COMMENT '会员id',
  `region_id` int(11) DEFAULT NULL COMMENT '渠道id',
  `start_time` timestamp NULL DEFAULT NULL COMMENT '会员开始时间',
  `end_time` timestamp NULL DEFAULT NULL COMMENT '会员结束时间',
  `is_expire` tinyint(2) DEFAULT '0' COMMENT '是否过期 0:false 1:true',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='会员信息表';

-- ----------------------------
-- Table structure for t_trans_vip_price
-- ----------------------------
DROP TABLE IF EXISTS `t_trans_vip_price`;
CREATE TABLE `t_trans_vip_price` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `vip_id` int(11) DEFAULT NULL COMMENT '会员主键',
  `region_id` int(11) DEFAULT NULL COMMENT '渠道id',
  `device_type_ids` varchar(32) DEFAULT NULL COMMENT '设备类型',
  `time` int(11) DEFAULT NULL COMMENT '开通时长(月)',
  `actual_amt` decimal(8,2) DEFAULT NULL COMMENT '原价',
  `discount_amt` decimal(8,2) DEFAULT NULL COMMENT '优惠金额',
  `pay_amt` decimal(8,2) DEFAULT NULL COMMENT '支付金额',
  `default_status` tinyint(2) DEFAULT NULL COMMENT '是否为默认',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='会员价格表';

-- ----------------------------
-- Table structure for t_cloud_manager_device_match
-- ----------------------------
DROP TABLE IF EXISTS `t_cloud_manager_device_match`;
CREATE TABLE `t_cloud_manager_device_match` (
  `id` bigint(11) NOT NULL AUTO_INCREMENT,
  `manager_user_account` varchar(32) DEFAULT NULL COMMENT '用户账号',
  `device_tag` varchar(64) DEFAULT NULL COMMENT '设备标识',
  `manager_user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `device_name` varchar(32) DEFAULT NULL COMMENT '设备名称',
  `default_status` tinyint(1) unsigned zerofill DEFAULT '0' COMMENT '是否默认 0:否 1:是',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='云管家配对表';

-- ----------------------------
-- Table structure for t_app_phone_log
-- ----------------------------
DROP TABLE IF EXISTS `t_app_phone_log`;
CREATE TABLE `t_app_phone_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `version` varchar(16) DEFAULT NULL COMMENT '版本名称',
  `version_code` int(8) DEFAULT NULL COMMENT '版本号',
  `url` varchar(512) DEFAULT NULL COMMENT '下载地址',
  `is_company` tinyint(2) DEFAULT NULL COMMENT '是否为企业版 0:否 1:是',
  `update_tag` int(2) DEFAULT NULL COMMENT '是否强制更新 0:否 1:是',
  `update_text` text COMMENT '更新内容',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Table structure for t_device_coupon_rel
-- ----------------------------
DROP TABLE IF EXISTS `t_device_coupon_rel`;
CREATE TABLE `t_device_coupon_rel` (
  `id` bigint(11) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `device_tag` varchar(32) DEFAULT NULL,
  `coupon_id` bigint(11) DEFAULT NULL COMMENT '优惠劵id',
  `is_used` tinyint(1) DEFAULT '0' COMMENT '是否使用（0：未使用，1：已使用）',
  `coupon_type` varchar(8) DEFAULT NULL COMMENT '优惠劵类型（VOICE:语音包,LOCAL:本地网盘,INTER:国际网盘, VIP:会员）',
  `used_time` timestamp NULL DEFAULT NULL COMMENT '使用时间',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `begin_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `is_expire` tinyint(1) DEFAULT '0' COMMENT '是否过期（0：否，1：是）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='设备优惠劵关联表';

-- ----------------------------
-- Table structure for t_device_cloud_file
-- ----------------------------
DROP TABLE IF EXISTS `t_device_cloud_file`;
CREATE TABLE `t_device_cloud_file` (
  `id` bigint(11) NOT NULL,
  `device_tag` varchar(32) DEFAULT NULL COMMENT '设备编号',
  `name` varchar(32) DEFAULT NULL COMMENT '文件名称',
  `text` varchar(128) DEFAULT NULL COMMENT '文件内容',
  `voice_url` text COMMENT '音频地址',
  `text_url` text COMMENT '文本地址',
  `business_type` varchar(16) DEFAULT NULL COMMENT '业务类型',
  `time` int(8) DEFAULT NULL COMMENT '音频长度',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Table structure for t_serve_doc
-- ----------------------------
DROP TABLE IF EXISTS `t_serve_doc`;
CREATE TABLE `t_serve_doc` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `serve_id` int(11) DEFAULT NULL COMMENT '服务id',
  `doc_name` varchar(32) DEFAULT NULL COMMENT '文档名称',
  `doc_url` varchar(255) DEFAULT NULL COMMENT '文档地址',
  `remark` varchar(255) DEFAULT NULL COMMENT '文档描述',
  `state` int(2) DEFAULT '0' COMMENT '文档状态 0-可用 1-不可用',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Table structure for t_device_serve
-- ----------------------------
DROP TABLE IF EXISTS `t_device_serve`;
CREATE TABLE `t_device_serve` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `serve_name` varchar(32) DEFAULT NULL COMMENT '服务名称',
  `remark` varchar(255) DEFAULT NULL COMMENT '服务描述',
  `url` varchar(255) DEFAULT NULL COMMENT '图表',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `state` int(2) DEFAULT '0' COMMENT '服务可用状态 0-可用 1-不可用',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='设备服务表';

-- ----------------------------
-- Table structure for t_device_ability
-- ----------------------------
DROP TABLE IF EXISTS `t_device_ability`;
CREATE TABLE `t_device_ability` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `ability_name` varchar(32) DEFAULT NULL COMMENT '能力名称',
  `remark` varchar(255) DEFAULT NULL COMMENT '能力描述',
  `url` varchar(255) DEFAULT NULL COMMENT '图表',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `state` int(2) DEFAULT '0' COMMENT '能力可用状态 0-可用 1-不可用',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='设备能力表';

-- ----------------------------
-- Table structure for t_trans_doc_log
-- ----------------------------
DROP TABLE IF EXISTS `t_trans_doc_log`;
CREATE TABLE `t_trans_doc_log` (
  `id` varchar(128) NOT NULL,
  `device_id` varchar(255) DEFAULT NULL COMMENT '设备',
  `ip` varchar(255) DEFAULT NULL COMMENT 'ip',
  `from_id` bigint(11) DEFAULT NULL COMMENT '源语言ID',
  `to_id` bigint(11) DEFAULT NULL COMMENT '目标语言ID',
  `content` longtext COMMENT '翻译内容',
  `result` longtext COMMENT '翻译结果',
  `channel_id` bigint(11) DEFAULT NULL COMMENT '翻译渠道',
  `region` varchar(255) DEFAULT NULL COMMENT '区域',
  `status` int(4) DEFAULT NULL COMMENT '状态',
  `time` bigint(11) DEFAULT NULL COMMENT '耗时',
  `remark` varchar(11) DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `seq` varchar(128) DEFAULT NULL COMMENT '翻译记录标识',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `seq` (`seq`),
  KEY `t_asr_log_create_time_index` (`create_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='文档翻译日志';

-- ----------------------------
-- Table structure for t_cloud_manager_component
-- ----------------------------
DROP TABLE IF EXISTS `t_cloud_manager_component`;
CREATE TABLE `t_cloud_manager_component` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `title` varchar(32) DEFAULT NULL COMMENT '标题',
  `img_url` varchar(128) DEFAULT NULL COMMENT '图标',
  `api_url` varchar(128) DEFAULT NULL COMMENT '接口地址',
  `region_id` int(11) DEFAULT NULL COMMENT '渠道id',
  `device_type_id` int(11) DEFAULT NULL COMMENT '设备类型id',
  `rout_tag` varchar(32) DEFAULT NULL COMMENT '前段跳转标示',
  `type` int(11) DEFAULT NULL COMMENT '组件类型 0:设备能力 1:设备服务',
  `sort` int(11) DEFAULT '0' COMMENT '排序值 从低到高',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `service_ids` varchar(32) DEFAULT NULL COMMENT '设备服务ids',
  `ability_ids` varchar(32) DEFAULT NULL COMMENT '设备能力ids',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='云管家组件表';

-- ----------------------------
-- Table structure for t_cloud_manager_user
-- ----------------------------
DROP TABLE IF EXISTS `t_cloud_manager_user`;
CREATE TABLE `t_cloud_manager_user` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(32) DEFAULT NULL COMMENT '用户名称',
  `sex` int(2) DEFAULT NULL COMMENT '普通用户性别，1 为男性，2 为女性',
  `user_account` varchar(16) DEFAULT NULL COMMENT '账号',
  `password` varchar(64) DEFAULT NULL COMMENT '密码',
  `country_code` varchar(8) DEFAULT NULL COMMENT '国家区号',
  `head_img_url` varchar(255) DEFAULT NULL COMMENT '头像地址',
  `wechat_name` varchar(64) DEFAULT NULL COMMENT '微信名称',
  `open_id` varchar(128) DEFAULT NULL,
  `access_token` varchar(128) DEFAULT NULL COMMENT '微信token',
  `refresh_token` varchar(128) DEFAULT NULL COMMENT '微信刷新token',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
  `state` int(2) DEFAULT '1' COMMENT '账号状态 0-禁用 1-正常 ',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `user_account` (`user_account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='云管家用户信息表';

-- ----------------------------
-- Table structure for t_device_system_info
-- ----------------------------
DROP TABLE IF EXISTS `t_device_system_info`;
CREATE TABLE `t_device_system_info` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '自增id',
  `device_tag` varchar(64) DEFAULT NULL COMMENT '设备标示',
  `device_id` bigint(11) DEFAULT NULL COMMENT '设备id',
  `device_type_id` int(11) DEFAULT NULL COMMENT '设备类型id',
  `sn` varchar(64) DEFAULT NULL COMMENT 'sn号',
  `mac` varchar(64) DEFAULT NULL COMMENT 'mac地址',
  `os` varchar(64) DEFAULT NULL COMMENT '固件号',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `battery` varchar(11) DEFAULT NULL COMMENT '设备电量',
  `link_mode` int(11) DEFAULT '0' COMMENT '链接方式  默认0-无 1-无线 2-有线',
  `device_name` varchar(16) DEFAULT NULL COMMENT '设备名称',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='设备系统信息表';

-- ----------------------------
-- Table structure for t_trans_vip_config_details
-- ----------------------------
DROP TABLE IF EXISTS `t_trans_vip_config_details`;
CREATE TABLE `t_trans_vip_config_details` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `vip_config_id` int(11) DEFAULT NULL COMMENT '会员配置id',
  `service_code` varchar(64) DEFAULT NULL COMMENT '服务code',
  `type` varchar(16) DEFAULT NULL COMMENT '类型 VIP:会员 NORMAL:普通用户 TEMPORARY:临时',
  `times` int(11) DEFAULT NULL COMMENT '次数',
  `infinite_status` tinyint(2) DEFAULT NULL COMMENT '是否无限次数 0:false 1:true',
  `price` decimal(8,2) DEFAULT NULL COMMENT '价格',
  `use_type` varchar(8) DEFAULT NULL COMMENT '使用类型:VIP:会员 ALL:所有',
  `default_status` tinyint(2) DEFAULT NULL COMMENT '是否为默认',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='会员配置详细表';

-- ----------------------------
-- Table structure for t_user_wallet_info
-- ----------------------------
DROP TABLE IF EXISTS `t_user_wallet_info`;
CREATE TABLE `t_user_wallet_info` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `balance` decimal(8,2) DEFAULT '0.00' COMMENT '余额',
  `freeze_balance` decimal(8,2) DEFAULT '0.00' COMMENT '冻结金额',
  `status` tinyint(2) DEFAULT NULL COMMENT '状态',
  `history_pay` decimal(8,2) DEFAULT '0.00' COMMENT '累计消费',
  `target` bigint(32) DEFAULT '0' COMMENT '更新标记',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Table structure for t_trans_async_doc_sub_task
-- ----------------------------
DROP TABLE IF EXISTS `t_trans_async_doc_sub_task`;
CREATE TABLE `t_trans_async_doc_sub_task` (
  `id` varchar(32) NOT NULL COMMENT 'id',
  `task_no` varchar(32) NOT NULL COMMENT '通道task_Id',
  `file_id` varchar(32) DEFAULT NULL COMMENT '文件id，转写失败的时候不存在文件id  channel_id 不为空时 此处为翻译狗订单号',
  `channel_id` int(2) DEFAULT NULL COMMENT '翻译通道id 翻译通道id 目前跑翻译狗 此字段为空',
  `device_tag` varchar(32) NOT NULL COMMENT '设备编号',
  `status` varchar(16) NOT NULL COMMENT '转写状态：FAIL-翻译失败，DOING-翻译中，SUCCESS-翻译完成',
  `msg` varchar(255) DEFAULT NULL COMMENT '翻译失败的状态描述',
  `is_del` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否已经删除掉了文件 0-未删除 1-已经删除',
  `is_transfer_txt` tinyint(1) NOT NULL COMMENT '是否为转写得到的源文本 0-false 1-true',
  `region_id` int(11) DEFAULT NULL COMMENT '渠道id',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '变更时间',
  `order_no` varchar(32) DEFAULT NULL COMMENT '翻译狗订单号',
  `file_size` decimal(10,0) DEFAULT NULL COMMENT '文件大小',
  `lang_id` int(11) DEFAULT NULL COMMENT '语言id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Table structure for t_user_wallet_record
-- ----------------------------
DROP TABLE IF EXISTS `t_user_wallet_record`;
CREATE TABLE `t_user_wallet_record` (
  `id` varchar(32) NOT NULL,
  `order_no` varchar(32) DEFAULT NULL COMMENT ' 订单号',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `business_type` varchar(16) DEFAULT NULL COMMENT '业务类型',
  `balance` decimal(8,2) DEFAULT NULL COMMENT '余额',
  `pay_coin` decimal(8,2) DEFAULT NULL COMMENT '消费云币',
  `operation` varchar(2) DEFAULT NULL COMMENT '操作类型（+：增加，-：减少）',
  `status` varchar(16) DEFAULT NULL COMMENT '订单状态状态',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Table structure for t_pay_coin_meal
-- ----------------------------
DROP TABLE IF EXISTS `t_pay_coin_meal`;
CREATE TABLE `t_pay_coin_meal` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `coin_num` decimal(8,2) DEFAULT NULL COMMENT '云币数量',
  `original_price` decimal(10,2) DEFAULT '0.00' COMMENT '原价（元）',
  `actual_price` decimal(10,2) DEFAULT '0.00' COMMENT '实付金额',
  `discount_type` varchar(16) DEFAULT NULL COMMENT '折扣类型（DISCOUNT:折扣,REDUCE:减免',
  `discount_detail` decimal(4,2) DEFAULT NULL COMMENT '优惠金额',
  `start_time` timestamp NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` timestamp NULL DEFAULT NULL COMMENT '结束时间',
  `times` int(11) DEFAULT NULL COMMENT '享受次数',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='云币充值套餐表';

-- ----------------------------
-- Table structure for t_pay_info
-- ----------------------------
DROP TABLE IF EXISTS `t_pay_info`;
CREATE TABLE `t_pay_info` (
  `id` bigint(11) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `order_no` varchar(32) DEFAULT NULL COMMENT '订单号',
  `pay_order_no` varchar(32) DEFAULT NULL COMMENT '交易订单号',
  `device_tag` varchar(32) DEFAULT NULL COMMENT '设备标识',
  `pay_type` varchar(8) DEFAULT NULL COMMENT '支付类型（VOICE:语音包，LOCAL:归属地网盘,INTER:国际网盘）',
  `meal_id` int(11) DEFAULT NULL COMMENT '套餐id',
  `meal_detail` varchar(64) DEFAULT NULL COMMENT '套餐详情',
  `original_amt` decimal(12,2) DEFAULT NULL COMMENT '原价',
  `pay_amt` decimal(12,2) DEFAULT NULL COMMENT '实际支付金额',
  `pay_channel` varchar(16) DEFAULT NULL COMMENT '支付渠道(支付宝：ALIPAY，微信：WX，银联：UNIONPAY)',
  `pay_status` int(2) DEFAULT NULL COMMENT '支付状态(0：待支付，1：支付中，2：支付成功，3：支付失败)',
  `pay_time` timestamp NULL DEFAULT NULL COMMENT '支付成功时间',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Table structure for t_trans_async_doc_task
-- ----------------------------
DROP TABLE IF EXISTS `t_trans_async_doc_task`;
CREATE TABLE `t_trans_async_doc_task` (
  `task_no` varchar(32) NOT NULL COMMENT '主键uuid',
  `file_id` varchar(32) DEFAULT NULL COMMENT '文件id',
  `channel_id` int(2) DEFAULT NULL COMMENT '翻译通道id 目前跑翻译狗 此字段为空',
  `region_id` int(11) NOT NULL COMMENT '渠道Id',
  `device_tag` varchar(32) NOT NULL COMMENT '设备编号',
  `status` tinyint(1) NOT NULL COMMENT '转写状态：-1-转写失败，1-创建成功，2-上传中，3-转写中，4-转写完成',
  `msg` varchar(255) DEFAULT NULL COMMENT '状态描述',
  `file_size` decimal(11,0) NOT NULL COMMENT '文件大小（KB）',
  `lang_id` int(11) NOT NULL COMMENT '语言id',
  `file_name` varchar(100) NOT NULL COMMENT '文件名',
  `is_del` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否已经删除了文件 0-未删除，1-已删除',
  `sky_drive_type` varchar(32) NOT NULL COMMENT '网盘类型',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '变更时间',
  `file_path` varchar(255) DEFAULT NULL COMMENT '文件位置 用于区分文件',
  PRIMARY KEY (`task_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Table structure for t_cloud_manager_feedback
-- ----------------------------
DROP TABLE IF EXISTS `t_cloud_manager_feedback`;
CREATE TABLE `t_cloud_manager_feedback` (
  `id` bigint(11) NOT NULL AUTO_INCREMENT COMMENT '自增id',
  `type` int(2) DEFAULT NULL COMMENT '反馈类型 0-登录问题 1-获取验证码问题 2-账号其他问题 3-设备问题 4-翻译问题 5-充值问题',
  `mobile` varchar(16) DEFAULT NULL COMMENT '手机号',
  `text` varchar(168) DEFAULT NULL COMMENT '问题描述',
  `username` varchar(32) DEFAULT NULL COMMENT '用户姓名',
  `device_tag` varchar(64) DEFAULT NULL COMMENT '设备唯一标识',
  `ip` varchar(16) DEFAULT NULL COMMENT 'ip地址',
  `network_status` varchar(16) DEFAULT NULL COMMENT '网络状态',
  `status` int(2) DEFAULT NULL COMMENT '处理状态 0-未处理 1-已处理',
  `processing_results` varchar(168) DEFAULT NULL COMMENT '处理描述',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `feedback_url` varchar(255) DEFAULT NULL COMMENT '反馈图片路径',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户反馈记录表';

-- ----------------------------
-- Table structure for t_trans_vip_pay_record
-- ----------------------------
DROP TABLE IF EXISTS `t_trans_vip_pay_record`;
CREATE TABLE `t_trans_vip_pay_record` (
  `id` varchar(64) NOT NULL,
  `pay_order_id` bigint(11) DEFAULT NULL COMMENT '订单号',
  `device_tag` varchar(32) DEFAULT NULL COMMENT '设备号',
  `region_id` int(11) DEFAULT NULL COMMENT '渠道id',
  `device_type_id` int(11) DEFAULT NULL COMMENT '设备类型id',
  `vip_id` int(11) DEFAULT NULL COMMENT '会员id',
  `pay_amt` decimal(10,2) DEFAULT NULL COMMENT '支付金额',
  `original_amt` decimal(10,2) DEFAULT NULL COMMENT '原价',
  `discount_amt` decimal(10,2) DEFAULT NULL COMMENT '优惠金额',
  `pay_type` varchar(16) DEFAULT NULL COMMENT '支付渠道(支付宝：ALIPAY，微信：WX，银联：UNIONPAY',
  `status` bigint(2) DEFAULT NULL COMMENT '支付状态(0：待支付，1：支付中，2：支付成功，3：支付失败)',
  `activity_ids` varchar(32) DEFAULT NULL COMMENT '活动集合',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='会员开通记录表';

-- ----------------------------
-- Table structure for t_trans_document
-- ----------------------------
DROP TABLE IF EXISTS `t_trans_document`;
CREATE TABLE `t_trans_document` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `order_no` varchar(32) DEFAULT NULL COMMENT '外部订单号',
  `region_id` int(11) DEFAULT NULL COMMENT '渠道id',
  `device_tag` varchar(32) DEFAULT NULL COMMENT '设备标识',
  `file_name` varchar(64) DEFAULT NULL COMMENT '文件名',
  `file_type` varchar(16) DEFAULT NULL COMMENT '文件类型',
  `source_file_id` varchar(32) DEFAULT NULL COMMENT '源文件id',
  `source_lang_id` int(11) DEFAULT NULL COMMENT '源语言id',
  `target_file_id` varchar(32) DEFAULT NULL COMMENT '目标文件id',
  `target_lang_id` int(11) DEFAULT NULL COMMENT '目标语言id',
  `channel` varchar(32) DEFAULT NULL COMMENT '渠道',
  `status` varchar(16) DEFAULT NULL COMMENT '翻译状态',
  `message` varchar(255) DEFAULT NULL COMMENT '描述',
  `is_del` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `ext` varchar(128) DEFAULT NULL COMMENT '扩展字段',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


-- ----------------------------
-- Table structure for t_trans_vip_config_temporary
-- ----------------------------
DROP TABLE IF EXISTS `t_trans_vip_config_temporary`;
CREATE TABLE `t_trans_vip_config_temporary` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `vip_id` int(11) DEFAULT NULL COMMENT '会员id',
  `region_id` int(11) DEFAULT NULL COMMENT '渠道id',
  `device_type_ids` varchar(64) DEFAULT NULL COMMENT '设备类型id',
  `service_code` varchar(128) DEFAULT NULL COMMENT '系统服务code',
  `status` bigint(2) DEFAULT '0' COMMENT '是否过期',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='Vip临时使用次数配置表';

-- ----------------------------
-- Table structure for t_trans_vip_config
-- ----------------------------
DROP TABLE IF EXISTS `t_trans_vip_config`;
CREATE TABLE `t_trans_vip_config` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `vip_id` int(11) DEFAULT NULL COMMENT 'vipid',
  `service_codes` varchar(128) DEFAULT NULL COMMENT '服务code',
  `region_id` int(11) DEFAULT NULL COMMENT '渠道id',
  `device_type_ids` varchar(32) DEFAULT NULL COMMENT '设备类型id',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='Vip配置表';

-- ----------------------------
-- Table structure for t_trans_vip_level
-- ----------------------------
DROP TABLE IF EXISTS `t_trans_vip_level`;
CREATE TABLE `t_trans_vip_level` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(32) DEFAULT NULL COMMENT '名称',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='会员等级表';
