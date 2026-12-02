package org.epsda.system.api.constants;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统基础元数据模块缓存 Key 前缀与默认 TTL 常量
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:18
 * Package Name: org.epsda.system.api.constants
 * Project Name: epsda-java-base
 */
public final class SystemCacheConstants {

    /**
     * 按字典编码缓存启用字典项列表的 Key 前缀（完整格式：system:dict:items:{dictCode}）
     */
    public static final String DICT_ITEMS_KEY_PREFIX = "system:dict:items:";

    /**
     * 全量扫描字典缓存键的 Redis SCAN 匹配模式（涵盖正常字典项与空值占位键）
     */
    public static final String DICT_ITEMS_KEY_PATTERN = DICT_ITEMS_KEY_PREFIX + "*";

    /**
     * 字典本地一级缓存（Caffeine）默认 TTL（秒），默认 2 分钟
     */
    public static final long DEFAULT_DICT_L1_TTL_SECONDS = 120L;

    /**
     * 字典二级分布式缓存（Redis）默认 TTL（秒），默认 6 小时
     */
    public static final long DEFAULT_DICT_L2_TTL_SECONDS = 21600L;

    /**
     * 字典二级缓存 TTL 随机抖动上限（秒），用于防止缓存雪崩，默认 5 分钟
     */
    public static final long DEFAULT_DICT_L2_TTL_JITTER_SECONDS = 300L;

    /**
     * 按参数键缓存系统参数值的 Key 前缀（完整格式：system:param:value:{paramKey}）
     */
    public static final String PARAM_VALUE_KEY_PREFIX = "system:param:value:";

    /**
     * 系统参数本地一级缓存（Caffeine）默认 TTL（秒），默认 2 分钟
     */
    public static final long DEFAULT_PARAM_L1_TTL_SECONDS = 120L;

    /**
     * 系统参数二级分布式缓存（Redis）默认 TTL（秒），默认 6 小时
     */
    public static final long DEFAULT_PARAM_L2_TTL_SECONDS = 21600L;

    /**
     * 系统参数二级缓存 TTL 随机抖动上限（秒），用于防止缓存雪崩，默认 5 分钟
     */
    public static final long DEFAULT_PARAM_L2_TTL_JITTER_SECONDS = 300L;

    private SystemCacheConstants() {
    }
}
