/*
 t_trans_weight表，删除了区域字段。
 t_trans_property表，重构了结构。
 t_trans_channel表，翻译类型大写。
 
 Version:2.0
 Date: 09/05/2020 16:02:14
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for t_trans_weight
-- ----------------------------
DROP TABLE IF EXISTS `t_trans_weight`;
CREATE TABLE `t_trans_weight`
(
    `id`          bigint(11) NOT NULL AUTO_INCREMENT,
    `trans_type`  varchar(8)          DEFAULT NULL COMMENT '翻译类型',
    `channel_id`  int(11)             DEFAULT NULL COMMENT '渠道id',
    `weight`      int(11)             DEFAULT NULL COMMENT '排序',
    `create_time` timestamp  NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` timestamp  NULL     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `channelId_transType` (`channel_id`, `trans_type`) COMMENT '通道id+翻译类型组合索引'
) ENGINE = InnoDB
  AUTO_INCREMENT = 19
  DEFAULT CHARSET = utf8 COMMENT ='翻译区域权重';

SET FOREIGN_KEY_CHECKS = 1;



DROP TABLE IF EXISTS `t_trans_property`;
CREATE TABLE `t_trans_property`
(
    `id`           int(11)    NOT NULL AUTO_INCREMENT COMMENT '主键',
    `channel_id`   int(11)    NOT NULL COMMENT '通道id',
    `name`         varchar(8)          DEFAULT NULL COMMENT '服务名-TT,TTS,ASR',
    `data`         json                DEFAULT NULL COMMENT '定制通道参数json',
    `expired_time` date       NOT NULL COMMENT '过期时间',
    `status`       tinyint(1) NOT NULL DEFAULT '1' COMMENT '状态',
    `create_time`  timestamp  NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  timestamp  NULL     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 35
  DEFAULT CHARSET = utf8 COMMENT ='翻译配置表';

SET FOREIGN_KEY_CHECKS = 1;



DROP TABLE IF EXISTS `t_trans_channel`;
CREATE TABLE `t_trans_channel`
(
    `id`           bigint(11) NOT NULL AUTO_INCREMENT,
    `channel_name` varchar(255)        DEFAULT NULL COMMENT '通道名称',
    `channel_code` varchar(255)        DEFAULT NULL COMMENT '通道编码',
    `create_time`  timestamp  NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  timestamp  NULL     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 7
  DEFAULT CHARSET = utf8 COMMENT ='翻译通道';

-- ----------------------------
-- Records of t_trans_channel
-- ----------------------------
BEGIN;
INSERT INTO `t_trans_channel`
VALUES (1, '百度', 'BAIDU', '2020-03-20 07:47:11', '2020-04-23 12:24:15');
INSERT INTO `t_trans_channel`
VALUES (2, '有道', 'YOUDAO', '2020-03-20 07:47:24', '2020-04-23 12:24:15');
INSERT INTO `t_trans_channel`
VALUES (3, '微软', 'MICROSOFT', '2020-03-20 07:47:41', '2020-04-23 12:24:15');
INSERT INTO `t_trans_channel`
VALUES (4, '谷歌', 'GOOGLE', '2020-03-20 07:48:19', '2020-04-23 12:24:15');
INSERT INTO `t_trans_channel`
VALUES (5, '小牛', 'NIU', '2020-03-20 07:48:29', '2020-04-23 12:24:15');
INSERT INTO `t_trans_channel`
VALUES (6, 'alefen', 'ALEFEN', '2020-03-20 07:48:40', '2020-04-23 12:24:15');
COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
