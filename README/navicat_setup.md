# 在 Navicat 中新建 `command_task_system` 数据库（操作步骤）

> 如果你不想手动建表，直接执行项目里的 SQL 脚本即可。

## 1. 新建数据库连接
1. 打开 Navicat，点击 **连接** -> **MySQL**。
2. 填写主机、端口（默认 3306）、用户名、密码。
3. 点击 **测试连接**，成功后保存。

## 2. 新建数据库（只建库）
1. 在左侧连接名上右键，选择 **新建数据库**。
2. 数据库名输入：`command_task_system`。
3. 字符集选择：`utf8mb4`。
4. 排序规则选择：`utf8mb4_general_ci`。
5. 点击保存。

## 3. 一次性创建库+表+初始数据（推荐）
1. 打开数据库连接后，点击 **新建查询**。
2. 打开并粘贴脚本：结尾附件。
3. 点击 **运行**（或 `Ctrl + R`）。
4. 刷新数据库，确认已出现：
   - `command_task_system` 库
   - `admin` 表
   - `user` 表

## 4. 后端配置对应数据库
在 `src/main/resources/application.yml` 中确认以下配置（尤其是库名）：

```yml
spring:
  datasource:
    username: root
    password: '123456'
    url: jdbc:mysql://localhost:3306/command_task_system?useUnicode=true&characterEncoding=utf-8&allowMultiQueries=true&useSSL=false&serverTimezone=GMT%2b8&allowPublicKeyRetrieval=true
```

如果你的 MySQL 账号、密码、端口不同，请按实际环境修改。

## 附件：创建库+表+初始数据脚本
```sql
-- 管理员表
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(64) NOT NULL COMMENT '账号',
  `password` VARCHAR(128) NOT NULL COMMENT '密码',
  `name` VARCHAR(64) DEFAULT NULL COMMENT '姓名',
  `phone` VARCHAR(32) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  `role` VARCHAR(32) NOT NULL DEFAULT 'ADMIN' COMMENT '角色',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='管理员表';

-- 普通用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(64) NOT NULL COMMENT '账号',
  `password` VARCHAR(128) NOT NULL COMMENT '密码',
  `name` VARCHAR(64) DEFAULT NULL COMMENT '姓名',
  `phone` VARCHAR(32) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  `role` VARCHAR(32) NOT NULL DEFAULT 'USER' COMMENT '角色',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='普通用户表';

-- 初始化演示数据（与登录逻辑兼容，明文密码）
INSERT INTO `admin` (`username`, `password`, `name`, `phone`, `email`, `role`)
VALUES ('admin', '123456', '系统管理员', '13800000000', 'admin@example.com', 'ADMIN');

INSERT INTO `user` (`username`, `password`, `name`, `phone`, `email`, `role`)
VALUES ('user', '123456', '普通用户', '13900000000', 'user@example.com', 'USER');
```