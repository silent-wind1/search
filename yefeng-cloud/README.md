# SpringCloud 学习项目

## Nacos

### 注意事项
yaml中的 namespace 对应的配置是 **Nacos 的命名空间 ID**
```yaml
spring:
  application:
    name: yefeng-order
  cloud:
    nacos:
      discovery:
        server-addr: ${spring.cloud.nacos.server-addr}
        namespace: 20220411 # 这里的namespace 对应 nacos 命名空间的id
```

搭建 MinIO，Docker 命令：

```shell
docker run --name minio \
  -p 9000:9000 \
  -p 9090:9090 \
  -d --restart=always \
  -e "MINIO_ROOT_USER=${MINIO_ROOT_USER}" \
  -e "MINIO_ROOT_PASSWORD=${MINIO_ROOT_PASSWORD}" \
  -v /opt/minio/data:/data \
  -v /opt/minio/config:/root/.minio \
  minio/minio:RELEASE.2025-04-22T22-12-26Z server /data --console-address ":9090"
```



### nacos redis配置
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password: '123456'
      database: 0
      timeout: 3000ms
```
