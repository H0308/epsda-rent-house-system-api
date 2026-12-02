# epsda-common-swagger

基于 Knife4j Next（OpenAPI 3 / Jakarta）封装的公共接口文档模块，通过 Spring Boot 3 自动装配机制（`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`）自动注册 `SwaggerAutoConfiguration`、`SwaggerProperties` 与 `OpenAPI` Bean，仅在 Servlet Web 服务中生效，不影响 WebFlux 网关。

## 引入依赖

版本已由父 POM 的 `dependencyManagement` 统一管理，业务微服务直接引入即可：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-swagger</artifactId>
</dependency>
```

## 业务微服务配置模板

在业务微服务的 `application.yml`（或后续 Nacos 配置中心）中添加如下配置。启用 Nacos 共享配置后，可将 `springdoc.swagger-ui`、`knife4j` 与通用的 `epsda.swagger.security` 提取为共享配置，各微服务仅保留 `packages-to-scan`、`title`、`description` 等差异项：

```yaml
springdoc:
  packages-to-scan: org.epsda.xxx.controller
  paths-to-match: /**
  swagger-ui:
    tags-sorter: alpha
    operations-sorter: alpha

knife4j:
  enable: true
  production: false
  setting:
    language: zh_cn

epsda:
  swagger:
    enabled: true
    title: 用户服务 API
    description: 用户服务接口文档
    version: 1.0.0
    terms-of-service: ""
    contact:
      name: ""
      email: ""
      url: ""
    license:
      name: ""
      url: ""
    security:
      enabled: true
      scheme-name: Authorization
      header-name: Authorization
      description: 认证令牌（如 Sa-Token 令牌）
```

## 属性说明

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `epsda.swagger.enabled` | `true` | 是否启用本模块的 `OpenAPI` 自动装配 |
| `epsda.swagger.title` | `${spring.application.name} API` | 文档标题，若应用名也为空则回退为 `epsda-java-base API` |
| `epsda.swagger.description` | `epsda-java-base 接口文档` | 文档描述 |
| `epsda.swagger.version` | `1.0.0` | 接口文档版本号 |
| `epsda.swagger.terms-of-service` | 空 | 服务条款链接，非空时写入文档 |
| `epsda.swagger.contact.*` | 空 | 联系人信息（`name`、`email`、`url`），至少一项非空时写入文档 |
| `epsda.swagger.license.*` | 空 | 许可证信息（`name`、`url`），`name` 非空时写入文档 |
| `epsda.swagger.security.enabled` | `true` | 是否开启全局请求头鉴权方案 |
| `epsda.swagger.security.scheme-name` | `Authorization` | OpenAPI 安全方案名称，为空时回退为 `header-name` |
| `epsda.swagger.security.header-name` | `Authorization` | 实际透传的 HTTP 请求头名称（可按 Sa-Token 的 `token-name` 调整） |
| `epsda.swagger.security.description` | `认证令牌（如 Sa-Token 令牌）` | 在线调试授权面板中的说明文案 |

## 使用说明

服务启动后可通过以下地址访问接口文档与 OpenAPI 描述文件：

- Knife4j 文档页面：`http://<host>:<port>/doc.html`
- OpenAPI 3 JSON（可用于导入 Postman）：`http://<host>:<port>/v3/api-docs`

`epsda.swagger.security` 用于在文档中声明业务接口所需的认证请求头，方便在在线调试时统一填写并自动携带令牌。对于登录、注册等无需认证的公开接口，可在对应 Controller 或接口方法上添加空的 `@SecurityRequirements` 注解取消鉴权标记。如需对文档页面本身开启访问认证，请通过 Knife4j 的 `knife4j.basic.*` 配置或在网关与 Sa-Token 拦截器中限制 `/doc.html` 及 `/v3/api-docs` 的访问。

如需完全接管默认 `OpenAPI` 定义，业务微服务可自行声明一个 `OpenAPI` Bean，默认自动装配会因 `@ConditionalOnMissingBean` 自动退让。生产环境建议将 `knife4j.production` 设为 `true` 或关闭 `springdoc.api-docs.enabled`。
