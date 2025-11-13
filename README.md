## 1. 更新系统
首先，确保系统软件包是最新的：
```bash
sudo apt update && sudo apt upgrade -y
```

## 2. 安装 Nginx
### 安装 Nginx
```bash
sudo apt install nginx -y
```

### 启动 Nginx
```bash
sudo systemctl start nginx
sudo systemctl enable nginx  # 开机自启
```

### 检查 Nginx 运行状态
```bash
systemctl status nginx
```
如果 Nginx 运行成功，可以在浏览器访问 `http://your-server-ip`，应该能看到 **Nginx 欢迎页面**。

### 配置 Nginx
```bash
sudo vim /etc/nginx/nginx.conf
```
在配置文件http对象内中添加以下内容：
```nginx
server {
    listen       7000;
    server_name  localhost;

    root /project/server;

    location / {
            try_files $uri $uri/ /admin/index.html;
    }

    location ^~ /admin {
            try_files $uri $uri/ /admin/index.html;
    }
}
server {
    listen       80;
    server_name  my_domain;
    keepalive_timeout   70;
    charset utf-8;

    location / {
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header REMOTE-HOST $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;

            proxy_pass http://localhost:my_port;
    }

    location ^~ /admin/ {
        proxy_pass http://localhost:7000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
server {
    listen       443 ssl;
    server_name  my_domain;
    keepalive_timeout   70;
    charset utf-8;

    ssl_certificate my_pem;
    ssl_certificate_key my_key;
    ssl_protocols TLSv1 TLSv1.1 TLSv1.2;
    ssl_ciphers HIGH:!aNULL:!MD5;

    location / {
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header REMOTE-HOST $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;

            proxy_pass http://localhost:my_port;
    }

    location ^~ /admin/ {
        proxy_pass http://localhost:7000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```
- `my_domain`：域名
- `my_port`：端口
- `my_pem`： ssl 证书文件
- `my_key`：ssl 私钥

### 重启 Nginx
```bash
nginx -s reload
```

## 3. 安装 MySQL 8.0
### 安装 MySQL
```bash
sudo apt install mysql-server -y
```

### 启动 MySQL
```bash
sudo systemctl start mysql
sudo systemctl enable mysql  # 开机自启
```

### 运行安全配置
```bash
sudo mysql_secure_installation
```
按照提示：
- 设置 root 密码等级
- 移除匿名用户（推荐：是）
- 禁止 root 远程登录（推荐：是）
- 删除 test 数据库（推荐：是）
- 重新加载权限表（推荐：是）

### 登录 MySQL
```bash
mysql -u root -p
```
无需输入密码直接按回车后即可进入 MySQL。

### 创建数据库
```sql
CREATE DATABASE my_database CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
- `my_database`：数据库名称

### 创建用户（可选）
```sql
CREATE USER 'my_user'@'localhost' IDENTIFIED BY 'my_password';
GRANT ALL PRIVILEGES ON my_database.* TO 'my_user'@'localhost';
FLUSH PRIVILEGES;
```
- `my_user`：新用户的用户名
- `my_password`：用户密码
- `my_database`：数据库名称
- `localhost`：表示该用户只能从本机连接 MySQL，如果需要远程访问，可以改为 `'%‘`

### 退出 MySQL
```bash
exit
```

## 4. 安装 Redis
### 安装 Redis
```bash
sudo apt install redis -y
```

### 启动 Redis
```bash
sudo systemctl start redis
```

### 测试 Redis 是否正常运行
```bash
redis-cli ping
```
如果返回 `PONG`，说明 Redis 运行正常。

## 5. 安装 Java 21
### 安装 OpenJDK 21
```bash
sudo apt install openjdk-21-jdk -y
```

### 检查 Java 版本
```bash
java -version
```
应该会输出：
```
openjdk version "21.x.x" ...
```

## 6. 配置防火墙（可选）
如果 Ubuntu 开启了防火墙（`ufw`），需要开放相应的端口：
```bash
sudo ufw allow 'Nginx Full'
sudo ufw allow 3306  # MySQL
sudo ufw allow 6379  # Redis
sudo ufw allow 22    # SSH（如果远程连接）
```
然后启用防火墙：
```bash
sudo ufw enable
sudo ufw status
```

## 7. 验证安装
```bash
nginx -v  # 检查 Nginx 版本
mysql --version  # 检查 MySQL 版本
redis-server --version  # 检查 Redis 版本
java -version  # 检查 Java 版本
```

## 完成！🎉