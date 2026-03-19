package cn.iocoder.yudao.module.activation.service.rule;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.activation.controller.admin.rule.vo.ActivationRulePageReqVO;
import cn.iocoder.yudao.module.activation.controller.admin.rule.vo.ActivationRuleSaveReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.rule.ActivationRuleDO;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 激活码规则配置 Service 接口
 *
 * @author Lilia
 */
public interface ActivationRuleService {

    /**
     * 创建激活码规则配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createRule(@Valid ActivationRuleSaveReqVO createReqVO);

    /**
     * 更新激活码规则配置
     *
     * @param updateReqVO 更新信息
     */
    void updateRule(@Valid ActivationRuleSaveReqVO updateReqVO);

    /**
     * 删除激活码规则配置
     *
     * @param id 编号
     */
    void deleteRule(Long id);

    /**
    * 批量删除激活码规则配置
    *
    * @param ids 编号
    */
    void deleteRuleListByIds(List<Long> ids);

    /**
     * 获得激活码规则配置
     *
     * @param id 编号
     * @return 激活码规则配置
     */
    ActivationRuleDO getRule(Long id);

    /**
     * 获得激活码规则配置分页
     *
     * @param pageReqVO 分页查询
     * @return 激活码规则配置分页
     */
    PageResult<ActivationRuleDO> getRulePage(ActivationRulePageReqVO pageReqVO);

    List<ActivationRuleDO> getRuleList();

    Map<Long, String> handleDataNames(List<Long> dataIds, String purpose);

    Map<Long, String> handleDataNames4Map(Map<String, Set<Long>> purposeToDataIdsMap);
}