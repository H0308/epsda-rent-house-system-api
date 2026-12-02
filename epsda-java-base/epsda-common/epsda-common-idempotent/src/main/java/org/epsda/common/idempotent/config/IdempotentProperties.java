package org.epsda.common.idempotent.config;

import lombok.Data;
import org.epsda.common.idempotent.constants.IdempotentConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

/**
 * Created with IntelliJ IDEA.
 * Description: 接口防重复提交与幂等模块外部化配置属性
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.config
 * Project Name: epsda-java-base
 */
@Data
@ConfigurationProperties(prefix = IdempotentConstants.CONFIG_PREFIX)
public class IdempotentProperties {

    /**
     * 是否启用接口防重复提交切面（默认开启）
     */
    private boolean enabled = true;

    /**
     * Redis 防重占位 Key 前缀
     */
    private String keyPrefix = IdempotentConstants.DEFAULT_KEY_PREFIX;

    /**
     * 默认防重复提交时间窗口（毫秒）
     */
    private long defaultIntervalMs = IdempotentConstants.DEFAULT_INTERVAL_MS;

    /**
     * 预留严格幂等模式使用的请求头名称
     */
    private String headerName = IdempotentConstants.DEFAULT_HEADER_NAME;

    /**
     * 当 Redis 不可用或发生异常时是否降级放行（默认放行以避免阻塞业务写接口）
     */
    private boolean failOpen = true;

    /**
     * 解析并规范化 Redis Key 前缀，确保以冒号结尾
     *
     * @return 规范化后的 Key 前缀
     */
    public String resolveKeyPrefix() {
        String raw = StringUtils.hasText(keyPrefix) ? keyPrefix.trim() : IdempotentConstants.DEFAULT_KEY_PREFIX;
        return raw.endsWith(IdempotentConstants.KEY_SEPARATOR) ? raw : raw + IdempotentConstants.KEY_SEPARATOR;
    }

    /**
     * 解析有效的默认防重窗口时长（毫秒）
     *
     * @return 大于 0 的毫秒数
     */
    public long resolveDefaultIntervalMs() {
        return defaultIntervalMs > 0 ? defaultIntervalMs : IdempotentConstants.DEFAULT_INTERVAL_MS;
    }
}
