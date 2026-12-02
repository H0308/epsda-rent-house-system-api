package org.epsda.common.cache.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Created with IntelliJ IDEA.
 * Description: 两级缓存公共模块配置属性
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 16:55
 * Package Name: org.epsda.common.cache.config
 * Project Name: epsda-java-base
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "epsda.cache")
public class TwoLevelCacheProperties {

    /**
     * 是否开启两级缓存自动装配
     */
    private boolean enabled = true;

    /**
     * Caffeine 本地一级缓存配置
     */
    private LocalProperties local = new LocalProperties();

    /**
     * 空值占位防缓存穿透配置
     */
    private NullValueProperties nullValue = new NullValueProperties();

    /**
     * Caffeine 本地一级缓存参数
     */
    @Getter
    @Setter
    public static class LocalProperties {

        /**
         * 初始容量
         */
        private int initialCapacity = 100;

        /**
         * 最大缓存条目数
         */
        private long maximumSize = 10_000L;

        /**
         * 默认写入过期时长
         */
        private Duration defaultTtl = Duration.ofMinutes(5);

        /**
         * 是否开启 Caffeine 命中率与淘汰统计
         */
        private boolean recordStats = false;
    }

    /**
     * 空值占位防缓存穿透参数
     */
    @Getter
    @Setter
    public static class NullValueProperties {

        /**
         * 回源结果为 null 时，默认是否缓存空值占位以防止缓存穿透
         */
        private boolean enabled = true;

        /**
         * 空值占位的默认过期时长（应明显短于正常业务缓存）
         */
        private Duration ttl = Duration.ofSeconds(60);
    }
}
