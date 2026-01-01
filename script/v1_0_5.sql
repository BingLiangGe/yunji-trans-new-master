-- 云管家组件表增加版本号和操作系统
ALTER TABLE `t_cloud_manager_component`
ADD COLUMN `version` varchar(16) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '版本号' AFTER `sort`,
ADD COLUMN `system` varchar(16) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '操作系统(PC, ANDROID, IOS)' AFTER `version`;

-- 设备类型增加code
ALTER TABLE `t_device_type`
ADD COLUMN `code` varchar(8) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '类型code' AFTER `remark`,
DROP PRIMARY KEY,
ADD PRIMARY KEY (`id`) USING BTREE;

--文件表阿里云文件夹可以为空
ALTER TABLE `t_trans_cloud_file`
MODIFY COLUMN `oss_folder` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '音频oss文件夹' AFTER `oss_url`,
MODIFY COLUMN `oss_key` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '音频oss的key' AFTER `oss_folder`;

--绑定表增加用户id
ALTER TABLE `t_cloud_manager_device_match`
ADD COLUMN `manager_user_id` int(11) NULL COMMENT '用户id' AFTER `id`;

ALTER TABLE `t_cloud_manager_banner`
ADD COLUMN `action` varchar(8) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '前段标示 ac:activit web:网页' AFTER `sort`,
ADD COLUMN `ext` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '扩展字段 json' AFTER `action`,
DROP PRIMARY KEY,
ADD PRIMARY KEY (`id`) USING BTREE;

ALTER TABLE `t_cloud_manager_user`
ADD COLUMN `country_code` varchar(8) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '国家区号' AFTER `password`;

INSERT INTO `t_cloud_manager_component`(`title`, `img_url`, `api_url`, `region_id`, `device_type_id`, `rout_tag`, `type`, `sort`, `create_time`, `update_time`) VALUES ('乐聊', 'http://yunji-speech-hk.oss-accelerate.aliyuncs.com/image/乐聊.png', 'www.baidu.com', 62, 57, 'CHAT', 1, 0, '2020-08-07 19:38:59', '2020-08-10 10:01:01');
INSERT INTO `t_cloud_manager_component`( `title`, `img_url`, `api_url`, `region_id`, `device_type_id`, `rout_tag`, `type`, `sort`, `create_time`, `update_time`) VALUES ('同声传译', 'http://yunji-speech-hk.oss-accelerate.aliyuncs.com/image/同声传译.png', 'www.baidu.com', 62, 57, 'STN', 1, 0, '2020-08-07 19:38:59', '2020-08-10 10:00:50');
INSERT INTO `t_cloud_manager_component`( `title`, `img_url`, `api_url`, `region_id`, `device_type_id`, `rout_tag`, `type`, `sort`, `create_time`, `update_time`) VALUES ('对话翻译', 'http://yunji-speech-hk.oss-accelerate.aliyuncs.com/image/对话翻译.png', 'www.baidu.com', 62, 57, 'ATS', 0, 0, '2020-08-07 20:10:00', '2020-08-10 10:00:43');
INSERT INTO `t_cloud_manager_component`( `title`, `img_url`, `api_url`, `region_id`, `device_type_id`, `rout_tag`, `type`, `sort`, `create_time`, `update_time`) VALUES ('拍照翻译', 'http://yunji-speech-hk.oss-accelerate.aliyuncs.com/image/拍照翻译.png', 'www.baidu.com', 62, 57, 'OCR', 0, 0, '2020-08-07 20:10:00', '2020-08-10 10:00:36');
INSERT INTO `t_cloud_manager_component`(`title`, `img_url`, `api_url`, `region_id`, `device_type_id`, `rout_tag`, `type`, `sort`, `create_time`, `update_time`) VALUES ('文本翻译', 'http://yunji-speech-hk.oss-accelerate.aliyuncs.com/image/文本翻译.png', 'www.baidu.com', 62, 57, 'TT', 0, 0, '2020-08-07 21:20:22', '2020-08-10 10:01:06');
INSERT INTO `t_cloud_manager_component`(`title`, `img_url`, `api_url`, `region_id`, `device_type_id`, `rout_tag`, `type`, `sort`, `create_time`, `update_time`) VALUES ('语音快记', 'http://yunji-speech-hk.oss-accelerate.aliyuncs.com/image/语音速记.png', 'www.baidu.com', 62, 57, 'ASR', 0, 0, '2020-08-07 21:20:22', '2020-08-10 10:01:06');
INSERT INTO `t_cloud_manager_component`(`title`, `img_url`, `api_url`, `region_id`, `device_type_id`, `rout_tag`, `type`, `sort`, `create_time`, `update_time`) VALUES ('文档翻译', 'www.baidu.com', 'www.baidu.com', 62, 57, 'DOC', 0, 0, '2020-08-07 21:20:22', '2020-08-10 10:01:06');
INSERT INTO `t_cloud_manager_component`(`title`, `img_url`, `api_url`, `region_id`, `device_type_id`, `rout_tag`, `type`, `sort`, `create_time`, `update_time`) VALUES ('录音转写', 'http://yunji-speech-hk.oss-accelerate.aliyuncs.com/image/录音转写.png', 'www.baidu.com', 62, 57, 'TRANS_RECORD', 0, 0, '2020-08-07 21:20:22', '2020-08-10 10:01:06');


ALTER TABLE `t_cloud_manager_banner`
ADD COLUMN `type` varchar(8) NULL COMMENT 'banner类型 VIP:会员页面 INDEX:首页' AFTER `api_url`;

ALTER TABLE `t_device_type`
ADD COLUMN `type_code` varchar(8) NULL COMMENT '类型code' AFTER `name`;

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
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8 COMMENT='Vip配置表';

-- ----------------------------
-- Records of t_trans_vip_config
-- ----------------------------
BEGIN;
INSERT INTO `t_trans_vip_config` VALUES (1, 1, 'tt,ats', 5, '1,2,4,50,66', '2020-10-12 12:01:17', '2020-10-26 19:57:05');
INSERT INTO `t_trans_vip_config` VALUES (2, 2, 'ts,', 5, '5', '2020-11-09 18:28:39', '2020-11-13 14:21:45');
COMMIT;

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
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8 COMMENT='会员配置详细表';

-- ----------------------------
-- Records of t_trans_vip_config_details
-- ----------------------------
BEGIN;
INSERT INTO `t_trans_vip_config_details` VALUES (1, 1, 'tt', 'VIP', 0, 1, 0.00, NULL, 1, '2020-10-31 19:51:01', '2020-10-31 19:51:56');
INSERT INTO `t_trans_vip_config_details` VALUES (2, 1, 'tt', 'NORMAL', 0, 1, 0.00, NULL, 1, '2020-10-31 19:51:01', '2020-11-13 14:22:49');
COMMIT;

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
-- Records of t_trans_vip_config_temporary
-- ----------------------------
BEGIN;
COMMIT;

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
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8 COMMENT='会员等级表';

-- ----------------------------
-- Records of t_trans_vip_level
-- ----------------------------
BEGIN;
INSERT INTO `t_trans_vip_level` VALUES (1, 'vip', '2020-10-12 11:15:46', NULL);
COMMIT;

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
-- Records of t_trans_vip_pay_record
-- ----------------------------
BEGIN;
INSERT INTO `t_trans_vip_pay_record` VALUES ('252672643298230272', 143, '30', 5, 1, 1, 0.00, 0.00, 0.00, 'VIP', 2, NULL, '2020-10-31 19:55:53', NULL);
INSERT INTO `t_trans_vip_pay_record` VALUES ('252672825284886528', 144, '30', 5, 1, 1, 0.00, 0.00, 0.00, 'VIP', 2, NULL, '2020-10-31 19:56:36', NULL);
INSERT INTO `t_trans_vip_pay_record` VALUES ('252672826476068864', 145, '30', 5, 1, 1, 0.00, 0.00, 0.00, 'VIP', 2, NULL, '2020-10-31 19:56:37', NULL);
INSERT INTO `t_trans_vip_pay_record` VALUES ('252672827721777152', 146, '30', 5, 1, 1, 0.00, 0.00, 0.00, 'VIP', 2, NULL, '2020-10-31 19:56:37', NULL);
INSERT INTO `t_trans_vip_pay_record` VALUES ('254068635620868096', 148, '30', 5, 1, 1, 0.00, 0.00, 0.00, 'VIP', 2, NULL, '2020-11-04 16:23:04', NULL);
INSERT INTO `t_trans_vip_pay_record` VALUES ('254694265156796416', 167, '10', 5, 1, 1, 0.00, 0.00, 0.00, 'VIP', 2, NULL, '2020-11-06 09:49:05', NULL);
COMMIT;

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
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8 COMMENT='会员价格表';

BEGIN;
INSERT INTO `t_trans_vip_price` VALUES (1, 1, 5, '1', 1, 0.01, 0.00, NULL, 1, '2020-10-12 11:12:51', '2020-11-16 15:40:44');
INSERT INTO `t_trans_vip_price` VALUES (2, 1, NULL, NULL, 3, 0.02, 0.00, NULL, 1, '2020-10-12 11:12:51', '2020-11-16 15:40:46');
INSERT INTO `t_trans_vip_price` VALUES (3, 1, NULL, NULL, 6, 0.03, 0.00, NULL, 1, '2020-10-12 11:12:51', '2020-11-16 15:40:48');
INSERT INTO `t_trans_vip_price` VALUES (4, 1, NULL, NULL, 12, 0.04, 0.00, NULL, 1, '2020-10-12 11:12:51', '2020-11-16 15:40:52');
COMMIT;

DROP TABLE IF EXISTS `t_trans_vip_user_info`;
CREATE TABLE `t_trans_vip_user_info` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `device_tag` varchar(64) DEFAULT NULL COMMENT '设备号',
  `vip_id` int(11) DEFAULT NULL COMMENT '会员id',
  `start_time` timestamp NULL DEFAULT NULL COMMENT '会员开始时间',
  `end_time` timestamp NULL DEFAULT NULL COMMENT '会员结束时间',
  `is_expire` tinyint(2) DEFAULT '0' COMMENT '是否过期 0:false 1:true',
  `create_time` timestamp NULL DEFAULT NULL,
  `update_time` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8 COMMENT='会员信息表';
