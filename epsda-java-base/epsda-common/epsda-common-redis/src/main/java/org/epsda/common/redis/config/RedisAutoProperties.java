package org.epsda.common.redis.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Created with IntelliJ IDEA.
 * Description: Redis 公共模块配置属性
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 16:50
 * Package Name: org.epsda.common.redis.config
 * Project Name: epsda-java-base
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "epsda.redis")
public class RedisAutoProperties {

    /**
     * 是否开启当前模块的 Redis 自动装配
     */
    private boolean enabled = true;

    /**
     * 是否开启 Redisson 分布式锁服务自动装配
     */
    private boolean lockEnabled = true;
}
