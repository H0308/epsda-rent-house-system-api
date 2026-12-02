package org.epsda.system.service.config;

import lombok.Data;
import org.epsda.system.api.constants.SystemCacheConstants;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统字典服务缓存策略与查询边界配置属性
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:28
 * Package Name: org.epsda.system.service.config
 * Project Name: epsda-java-base
 */
@Data
@Component
@ConfigurationProperties(prefix = "epsda.system.dict")
public class SystemDictProperties {

    /**
     * 字典本地一级缓存（Caffeine）有效期（秒）
     */
    private long l1TtlSeconds = SystemCacheConstants.DEFAULT_DICT_L1_TTL_SECONDS;

    /**
     * 字典二级分布式缓存（Redis）基础有效期（秒）
     */
    private long l2TtlSeconds = SystemCacheConstants.DEFAULT_DICT_L2_TTL_SECONDS;

    /**
     * 字典二级缓存有效期随机抖动上限（秒），用于避免集中失效
     */
    private long l2TtlJitterSeconds = SystemCacheConstants.DEFAULT_DICT_L2_TTL_JITTER_SECONDS;

    /**
     * 单次批量查询允许的最大字典编码数量
     */
    private int maxBatchCodes = SystemServiceConstants.MAX_BATCH_DICT_CODES;

    /**
     * 解析有效的本地一级缓存 TTL（秒）
     *
     * @return 一级缓存 TTL（秒）
     */
    public long resolveL1TtlSeconds() {
        return l1TtlSeconds > 0L ? l1TtlSeconds : SystemCacheConstants.DEFAULT_DICT_L1_TTL_SECONDS;
    }

    /**
     * 解析有效的二级缓存基础 TTL（秒）
     *
     * @return 二级缓存基础 TTL（秒）
     */
    public long resolveL2TtlSeconds() {
        return l2TtlSeconds > 0L ? l2TtlSeconds : SystemCacheConstants.DEFAULT_DICT_L2_TTL_SECONDS;
    }

    /**
     * 解析有效的二级缓存 TTL 随机抖动上限（秒），小于 0 时视为不抖动
     *
     * @return 随机抖动上限（秒）
     */
    public long resolveL2TtlJitterSeconds() {
        return Math.max(0L, l2TtlJitterSeconds);
    }

    /**
     * 解析有效的批量字典编码数量上限
     *
     * @return 批量编码数量上限
     */
    public int resolveMaxBatchCodes() {
        return maxBatchCodes > 0 ? maxBatchCodes : SystemServiceConstants.MAX_BATCH_DICT_CODES;
    }
}
