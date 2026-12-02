package org.epsda.system.service.service;

import java.util.Collection;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统参数两级缓存读取与失效服务接口
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.service.service
 * Project Name: epsda-java-base
 */
public interface ParamCacheService {

    /**
     * 按参数键读取参数值（优先命中两级缓存，未命中自动回源数据库并防穿透）
     *
     * @param paramKey 参数键
     * @return 参数值（参数不存在时返回 null）
     */
    String getValue(String paramKey);

    /**
     * 批量按参数键读取参数值映射（L1 批量筛查 -> L2 MGET -> DB 一次 IN 批量回源，保序去重）
     *
     * @param paramKeys 参数键集合
     * @return 按入参顺序排列的参数键与参数值映射（不存在的参数键不出现在映射中）
     */
    Map<String, String> batchGetValues(Collection<String> paramKeys);

    /**
     * 在当前事务提交后失效指定参数键的两级缓存（无活跃事务时立即失效）
     *
     * @param paramKey 参数键
     */
    void evictAfterCommit(String paramKey);
}
