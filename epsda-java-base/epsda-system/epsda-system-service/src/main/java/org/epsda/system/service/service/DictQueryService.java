package org.epsda.system.service.service;

import org.epsda.system.api.vo.DictOptionVO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 面向业务消费与跨服务调用的字典只读查询服务接口
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:32
 * Package Name: org.epsda.system.service.service
 * Project Name: epsda-java-base
 */
public interface DictQueryService {

    /**
     * 按字典编码查询启用状态的字典选项列表
     *
     * @param dictCode 字典唯一编码
     * @return 启用选项列表
     */
    List<DictOptionVO> listEnabledOptions(String dictCode);

    /**
     * 批量按字典编码查询启用状态的字典选项映射
     *
     * @param dictCodes 字典编码集合
     * @return 按字典编码分组的启用选项映射
     */
    Map<String, List<DictOptionVO>> batchListEnabledOptions(Collection<String> dictCodes);

    /**
     * 根据字典编码与字典值查询对应的展示标签文案
     *
     * @param dictCode  字典唯一编码
     * @param itemValue 字典值
     * @return 展示标签（未命中或已禁用时返回 null）
     */
    String getItemLabel(String dictCode, String itemValue);

    /**
     * 校验指定字典值是否为对应字典类型下的有效启用值
     *
     * @param dictCode  字典唯一编码
     * @param itemValue 字典值
     * @return true 表示有效启用，false 表示不存在或已禁用
     */
    boolean isValidItemValue(String dictCode, String itemValue);
}
