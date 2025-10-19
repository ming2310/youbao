-- 用户表
CREATE TABLE `user` (
                        `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                        `phone` VARCHAR(11) NOT NULL COMMENT '手机号',
                        `openid` VARCHAR(128) NOT NULL COMMENT '微信openid',
                        `nickname` VARCHAR(64) DEFAULT '新用户' COMMENT '昵称',
                        `avatar_url` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
                        `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-正常',
                        `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_phone` (`phone`),
                        UNIQUE KEY `uk_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 收货地址表
CREATE TABLE `address` (
                           `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                           `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
                           `building` VARCHAR(20) NOT NULL COMMENT '宿舍楼号',
                           `room` VARCHAR(10) NOT NULL COMMENT '寝室号',
                           `latitude` DECIMAL(10, 7) NOT NULL COMMENT '纬度',
                           `longitude` DECIMAL(10, 7) NOT NULL COMMENT '经度',
                           `is_default` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否默认地址',
                           `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           PRIMARY KEY (`id`),
                           KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- 快递点表（预设快递点位置）
CREATE TABLE `delivery_point` (
                                  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                  `name` VARCHAR(50) NOT NULL COMMENT '快递点名称',
                                  `latitude` DECIMAL(10, 7) NOT NULL COMMENT '纬度',
                                  `longitude` DECIMAL(10, 7) NOT NULL COMMENT '经度',
                                  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-停用,1-启用',
                                  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='快递点表';

-- 订单表
CREATE TABLE `order` (
                         `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                         `orderNo` VARCHAR(20) NOT NULL COMMENT '订单编号',
                         `userId` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
                         `pickupCode` TEXT NOT NULL COMMENT '取件码',
                         `building` VARCHAR(20) NOT NULL COMMENT '宿舍楼号',
                         `room` VARCHAR(10) NOT NULL COMMENT '寝室号',
                         `packageSize` TINYINT NOT NULL COMMENT '包裹大小:0-小,1-中,2-大,3-行李',
                         `distance` INT NOT NULL COMMENT '配送距离(米)',
                         `price` DECIMAL(10,2) NOT NULL COMMENT '订单金额',
                         `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态:0-待支付,1-已支付,2-已接单,3-已完成,4-已取消',
                         `createTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         `updateTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                         `isDelete` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                         PRIMARY KEY (`id`),
                         UNIQUE KEY `ukOrderNo` (`orderNo`),
                         KEY `idxUserId` (`userId`),
                         KEY `idxStatus` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 支付表
CREATE TABLE `payment` (
                           `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                           `order_id` BIGINT UNSIGNED NOT NULL COMMENT '订单ID',
                           `transaction_id` VARCHAR(32) NOT NULL COMMENT '微信支付单号',
                           `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
                           `status` TINYINT NOT NULL COMMENT '支付状态:0-未支付,1-支付成功,2-支付失败',
                           `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
                           `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           PRIMARY KEY (`id`),
                           UNIQUE KEY `uk_order_id` (`order_id`),
                           UNIQUE KEY `uk_transaction_id` (`transaction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付表';

-- 通知表
CREATE TABLE `notification` (
                                `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                `title` VARCHAR(50) NOT NULL COMMENT '通知标题',
                                `content` TEXT NOT NULL COMMENT '通知内容',
                                `type` TINYINT NOT NULL COMMENT '类型:1-系统通知,2-广告',
                                `is_active` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否激活',
                                `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';