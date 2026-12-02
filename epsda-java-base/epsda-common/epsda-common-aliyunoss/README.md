# epsda-common-aliyunoss

基于阿里云 OSS Java SDK（`aliyun-sdk-oss`）封装的公共对象存储模块，通过 Spring Boot 3 自动装配机制（`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`）自动注册 `AliyunOssAutoConfiguration`、`AliyunOssProperties`、`OSS` 客户端与 `OssFileUtil` 工具类，并提供上传文件类型校验工具 `FileTypeCheckUtil`。

## 引入依赖

版本已由根工程父 POM 的 `dependencyManagement` 统一管理，业务微服务直接引入即可：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-aliyunoss</artifactId>
</dependency>
```

## 自动装配内容

自动装配类为 `org.epsda.common.aliyunoss.config.AliyunOssAutoConfiguration`，受类路径条件 `@ConditionalOnClass(OSS.class)` 与模块开关 `epsda.aliyun-oss.enabled`（默认 `true`）控制：

- `aliyunOssClient`：当配置了 `epsda.aliyun-oss.endpoint` 且容器中不存在自定义 `OSS` Bean 时自动创建，使用 `destroyMethod = "shutdown"` 在应用关闭时释放连接池与线程资源；若同时配置了 `epsda.aliyun-oss.region`，自动启用官方推荐的 V4 签名。
- `ossFileUtil`：当容器中存在 `OSS` Bean 且未定义自定义 `OssFileUtil` Bean 时自动注册。

## 配置属性说明

对应属性类 `org.epsda.common.aliyunoss.config.AliyunOssProperties`（前缀 `epsda.aliyun-oss`）：

| 配置项 | 必填 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `epsda.aliyun-oss.enabled` | 否 | `true` | 模块自动装配总开关 |
| `epsda.aliyun-oss.endpoint` | 是 | 无 | OSS 访问域名，支持裸域名或带 `http://`、`https://` 前缀 |
| `epsda.aliyun-oss.access-key-id` | 是 | 无 | 阿里云 AccessKey ID |
| `epsda.aliyun-oss.access-key-secret` | 是 | 无 | 阿里云 AccessKey Secret |
| `epsda.aliyun-oss.bucket-name` | 是 | 无 | 目标 Bucket 名称 |
| `epsda.aliyun-oss.region` | 否 | 无 | 地域标识（如 `cn-hangzhou`），配置后自动启用 V4 签名 |
| `epsda.aliyun-oss.custom-domain` | 否 | 无 | 自定义访问域名或 CDN 域名，未配置时默认拼接 `https://{bucketName}.{endpointHost}` |

## 业务微服务配置模板

建议敏感凭证通过 `.env` 或配置中心注入，不直接硬编码在配置文件中：

```yaml
epsda:
  aliyun-oss:
    enabled: true
    endpoint: ${ALIYUN_OSS_ENDPOINT}
    access-key-id: ${ALIYUN_OSS_ACCESS_KEY_ID}
    access-key-secret: ${ALIYUN_OSS_ACCESS_KEY_SECRET}
    bucket-name: ${ALIYUN_OSS_ACCESS_BUCKET_NAME}
    # region: cn-hangzhou
    # custom-domain: https://cdn.example.com
```

## 工具类接口说明

`OssFileUtil` 提供以下核心方法，调用失败时统一抛出位于 `epsda-common-biz-exception` 的运行时异常 `OssException`（模块常量统一维护在 `epsda-common-domain` 的 `AliyunOssConstants` 中）：

- `upload(MultipartFile file)` / `upload(MultipartFile file, String directory)`：上传表单文件（支持可选目录前缀，自动生成唯一对象键并关闭输入流），返回访问地址。
- `download(String fileUrlOrObjectKey)`：按完整 URL 或对象键下载文件，返回包含对象键、文件名、MIME 类型与字节数组的封装对象 `OssFileObject`。

`FileTypeCheckUtil.validateFileType(MultipartFile file, FileType fileType)` 用于校验上传文件的扩展名与 MIME 类型是否匹配允许的类型集合（`FileType` 枚举统一维护在 `epsda-common-domain` 中，当前内置 `FileType.IMAGE`）。
