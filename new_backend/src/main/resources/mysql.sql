use learn_system;

CREATE TABLE `user` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
                        `username` VARCHAR(255) NOT NULL UNIQUE COMMENT '用户名（唯一）',
                        `account` VARCHAR(255) COMMENT '用户昵称（可选）',
                        `password_hash` VARCHAR(255) NOT NULL COMMENT 'MD5加密后的密码',
                        `email` VARCHAR(255) COMMENT '邮箱地址（可选）',
                        `address` VARCHAR(500) COMMENT '地址',
                        `avatar` VARCHAR(500) COMMENT '头像URL',

                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

alter table user
    add role varchar(50) null comment '角色';

INSERT INTO user (username, account, password_hash, email, address, avatar, role)
VALUES ('admin', '管理员', 'e10adc3949ba59abbe56e057f20f883e', NULL, NULL, NULL, 'admin');