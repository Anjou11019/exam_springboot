# exam_springboot 接口文档

## 1. 基础信息

- **项目类型**：Spring Boot + MyBatis
- **默认服务地址**：`http://localhost:9999`
- **统一返回结构**：

```json
{
  "code": "200",
  "msg": "请求成功",
  "data": {}
}
```

- `code="200"` 代表成功；失败通常为 `500` 或业务自定义（如 `401`）。

## 2. 鉴权说明（JWT）

- 除 `/login`、`/register` 外，其他接口均被拦截器校验。  
- token 传递方式：
  - 请求头：`token: <JWT>`（推荐）
  - 或请求参数：`?token=<JWT>`
- 登录成功后返回用户对象中的 `token` 字段。

---

## 3. 通用接口（WebController）

### 3.1 Hello
- **URL**：`GET /hello`
- **鉴权**：需要 token
- **请求参数**：无
- **成功响应示例**：

```json
{
  "code": "200",
  "msg": "请求成功",
  "data": "Hello World"
}
```

### 3.2 Admin 测试接口
- **URL**：`GET /admin`
- **鉴权**：需要 token
- **请求参数**：
  - `name`（query，必填，必须为 `admin`）
- **成功响应示例**：

```json
{
  "code": "200",
  "msg": "请求成功",
  "data": "admin"
}
```

### 3.3 登录
- **URL**：`POST /login`
- **鉴权**：不需要
- **Content-Type**：`application/json`
- **请求体**：

```json
{
  "username": "admin",
  "password": "123456",
  "role": "ADMIN"
}
```

> `role` 取值：`ADMIN` / `USER`

- **成功响应（示例）**：

```json
{
  "code": "200",
  "msg": "请求成功",
  "data": {
    "id": 1,
    "username": "admin",
    "name": "系统管理员",
    "phone": "13800000000",
    "email": "admin@example.com",
    "role": "ADMIN",
    "token": "<JWT>"
  }
}
```

### 3.4 注册（普通用户）
- **URL**：`POST /register`
- **鉴权**：不需要
- **Content-Type**：`application/json`
- **请求体**：

```json
{
  "username": "new_user",
  "password": "123456",
  "name": "新用户",
  "phone": "13900000000",
  "email": "new_user@example.com"
}
```

- **说明**：
  - `role` 服务端会设置为 `USER`
  - 若密码为空，默认 `123456`
  - 若名称为空，默认等于用户名

---

## 4. 管理员接口（AdminController）

> 路径前缀：`/admin`

### 4.1 新增管理员
- **URL**：`POST /admin/add`
- **鉴权**：需要 token
- **Body(JSON)**：

```json
{
  "username": "admin2",
  "password": "123456",
  "name": "管理员2",
  "phone": "13811112222",
  "email": "admin2@example.com"
}
```

### 4.2 更新管理员
- **URL**：`PUT /admin/update`
- **鉴权**：需要 token
- **Body(JSON)**：

```json
{
  "id": 2,
  "username": "admin2",
  "password": "123456",
  "name": "管理员2-更新",
  "phone": "13811112222",
  "email": "admin2@example.com",
  "role": "ADMIN"
}
```

### 4.3 删除管理员
- **URL**：`DELETE /admin/delete/{id}`
- **鉴权**：需要 token
- **Path 参数**：`id`

### 4.4 批量删除管理员
- **URL**：`DELETE /admin/deleteBatch`
- **鉴权**：需要 token
- **Body(JSON)**：

```json
[
  { "id": 2 },
  { "id": 3 }
]
```

### 4.5 查询管理员列表
- **URL**：`GET /admin/selectAll`
- **鉴权**：需要 token
- **Query 参数（可选）**：
  - `username`：按账号模糊查询
  - `name`：按名称模糊查询

### 4.6 分页查询管理员
- **URL**：`GET /admin/selectPage`
- **鉴权**：需要 token
- **Query 参数**：
  - `pageNum`（默认 1）
  - `pageSize`（默认 10）
  - `username`（可选）
  - `name`（可选）
- **返回**：`PageInfo<Admin>`

### 4.7 导出管理员 Excel
- **URL**：`GET /admin/export`
- **鉴权**：需要 token
- **Query 参数（可选）**：
  - `ids`：按 id 列表导出，逗号分隔，如 `1,2,3`
  - `username`、`name`：筛选条件
- **响应**：Excel 文件流（`.xlsx`）

### 4.8 导入管理员 Excel
- **URL**：`POST /admin/import`
- **鉴权**：需要 token
- **Content-Type**：`multipart/form-data`
- **表单字段**：
  - `file`：Excel 文件
- **Excel 表头要求**：`账号`、`名称`、`电话`、`邮箱`

---

## 5. 用户接口（UserController）

> 路径前缀：`/user`

### 5.1 新增用户
- **URL**：`POST /user/add`
- **鉴权**：需要 token
- **Body(JSON)**：同管理员新增结构（角色自动设为 `USER`）

### 5.2 更新用户
- **URL**：`PUT /user/update`
- **鉴权**：需要 token

### 5.3 删除用户
- **URL**：`DELETE /user/delete/{id}`
- **鉴权**：需要 token

### 5.4 批量删除用户
- **URL**：`DELETE /user/deleteBatch`
- **鉴权**：需要 token
- **Body(JSON)**：

```json
[
  { "id": 2 },
  { "id": 3 }
]
```

### 5.5 查询用户列表
- **URL**：`GET /user/selectAll`
- **鉴权**：需要 token
- **Query 参数（可选）**：`username`、`name`

### 5.6 分页查询用户
- **URL**：`GET /user/selectPage`
- **鉴权**：需要 token
- **Query 参数**：`pageNum`、`pageSize`、`username`、`name`
- **返回**：`PageInfo<User>`

### 5.7 导出用户 Excel
- **URL**：`GET /user/export`
- **鉴权**：需要 token
- **Query 参数（可选）**：`ids`、`username`、`name`
- **响应**：Excel 文件流（`.xlsx`）

### 5.8 导入用户 Excel
- **URL**：`POST /user/import`
- **鉴权**：需要 token
- **Content-Type**：`multipart/form-data`
- **表单字段**：`file`
- **Excel 表头要求**：`账号`、`名称`、`电话`、`邮箱`

---

## 6. 数据模型（简化）

### 6.1 Account/Admin/User 通用字段

| 字段 | 类型 | 说明 |
|---|---|---|
| id | Integer | 主键 |
| username | String | 账号 |
| password | String | 密码 |
| name | String | 名称 |
| phone | String | 电话 |
| email | String | 邮箱 |
| role | String | 角色（ADMIN/USER） |
| token | String | JWT（登录返回） |

### 6.2 导出专用查询字段

| 字段 | 说明 |
|---|---|
| ids | 逗号分隔 id 串，如 `1,2,3` |
| idsArr | 服务端拆分后的数组（内部使用） |

---

## 7. 常见错误码

| code | 含义 | 常见场景 |
|---|---|---|
| 200 | 请求成功 | 正常调用 |
| 500 | 业务失败 | 账号重复、账号不存在、密码错误等 |
| 401 | 无权限 | 缺少 token、token 无效或过期 |

---

## 8. 调用示例（curl）

### 8.1 登录获取 token

```bash
curl -X POST http://localhost:9999/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456","role":"ADMIN"}'
```

### 8.2 带 token 查询用户分页

```bash
curl "http://localhost:9999/user/selectPage?pageNum=1&pageSize=10" \
  -H "token: <你的JWT>"
```