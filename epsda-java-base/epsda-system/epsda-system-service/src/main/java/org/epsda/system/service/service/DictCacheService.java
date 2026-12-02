package org.epsda.system.service.service;

import org.epsda.system.api.vo.DictOptionVO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统字典两级缓存管理服务接口
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:30
 * Package Name: org.epsda.system.service.service
 * Project Name: epsda-java-base
 */
public interface DictCacheService {

    /**
     * 按字典编码读取启用状态的字典选项列表（优先命中两级缓存，未命中自动回源数据库并防穿透）
     *
     * @param dictCode 字典唯一编码
     * @return 不可变的启用选项列表（不存在或已禁用时返回空列表）
     */
    List<DictOptionVO> listEnabledOptions(String dictCode);

    /**
     * 批量按字典编码读取启用状态的字典选项映射（L1 批量筛查 -> L2 MGET -> DB 两次 IN 批量回源，保序去重）
     *
     * @param dictCodes 已规整且去重的字典唯一编码集合
     * @return 按入参顺序排列的启用选项映射
     */
    Map<String, List<DictOptionVO>> batchListEnabledOptions(Collection<String> dictCodes);

    /**
     * 在当前事务提交后失效指定字典编码的两级缓存（无活跃事务时立即失效）
     *
     * @param dictCode 字典唯一编码
     */
    void evictAfterCommit(String dictCode);

    /**
     * 手动刷新单个字典编码的缓存（失效旧值，若字典类型启用则立即回源预热）
     *
     * @param dictCode 字典唯一编码
     */
    void refreshByCode(String dictCode);

    /**
     * 手动清理全量字典缓存（下次访问时按需回源重建）
     */
    void refreshAll();
}
