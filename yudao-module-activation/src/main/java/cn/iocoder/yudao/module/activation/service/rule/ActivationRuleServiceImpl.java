package cn.iocoder.yudao.module.activation.service.rule;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.activation.controller.admin.rule.vo.ActivationRulePageReqVO;
import cn.iocoder.yudao.module.activation.controller.admin.rule.vo.ActivationRuleSaveReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.rule.ActivationRuleDO;
import cn.iocoder.yudao.module.activation.dal.mysql.rule.ActivationRuleMapper;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.activation.enums.ErrorCodeConstants.RULE_NOT_EXISTS;

/**
 * 激活码规则配置 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ActivationRuleServiceImpl implements ActivationRuleService {

    @Resource
    private ActivationRuleMapper ruleMapper;

    @Resource
    private CmsToolsService toolsService;

    @Override
    public Long createRule(ActivationRuleSaveReqVO reqVO) {
        // 插入
        ActivationRuleDO rule = BeanUtils.toBean(reqVO, ActivationRuleDO.class);
        rule.setId(IdUtils.getSnowflakeId());
        if(reqVO.getValidTime().length == 2){
            rule.setValidFrom(reqVO.getValidTime()[0]);
            rule.setValidTo(reqVO.getValidTime()[1]);
        }else if(reqVO.getValidDays() == null || reqVO.getValidDays() == 0){
            rule.setValidDays(365);
        }
        ruleMapper.insert(rule);
        // 返回
        return rule.getId();
    }

    @Override
    public void updateRule(ActivationRuleSaveReqVO reqVO) {
        // 校验存在
        validateRuleExists(reqVO.getId());
        // 更新
        ActivationRuleDO updateObj = BeanUtils.toBean(reqVO, ActivationRuleDO.class);
        updateObj.setValidFrom(reqVO.getValidTime()[0]);
        updateObj.setValidTo(reqVO.getValidTime()[1]);
        ruleMapper.updateById(updateObj);
    }

    @Override
    public void deleteRule(Long id) {
        // 校验存在
        validateRuleExists(id);
        // 删除
        ruleMapper.deleteById(id);
    }

    @Override
        public void deleteRuleListByIds(List<Long> ids) {
        // 删除
        ruleMapper.deleteByIds(ids);
        }


    private void validateRuleExists(Long id) {
        if (ruleMapper.selectById(id) == null) {
            throw exception(RULE_NOT_EXISTS);
        }
    }

    @Override
    public ActivationRuleDO getRule(Long id) {
        ActivationRuleDO ruleDO = ruleMapper.selectById(id);
        if (ruleDO == null) {
            throw exception(RULE_NOT_EXISTS);
        }
        return ruleDO;
    }

    @Override
    public PageResult<ActivationRuleDO> getRulePage(ActivationRulePageReqVO pageReqVO) {
        return ruleMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ActivationRuleDO> getRuleList() {
        return ruleMapper.selectList();
    }


    @Override
    public Map<Long, String> handleDataNames(List<Long> dataIds, String purpose) {
        Map<Long, String> dataNames = new HashMap<>();
        switch (purpose) {
            case "tools":
                List<CmsToolsDO> list = toolsService.getToolsByIds(dataIds);
                dataNames = list.stream()
                        .collect(Collectors.toMap(
                                CmsToolsDO::getContentId,
                                CmsToolsDO::getName,
                                (existing, replacement) -> replacement, // 重复键时保留新值
                                HashMap::new // 显式使用HashMap，允许值为null
                        ));
                break;
            case "download", "coupon", "point":
            default:
                break;
        }
        return dataNames;
    }

    @Override
    public Map<Long, String> handleDataNames4Map(Map<String, Set<Long>> purposeToDataIdsMap) {
        Map<Long, String> dataIdToNameMap  = new HashMap<>();
        purposeToDataIdsMap.forEach((purpose, dataIds) -> {
            if (CollUtil.isEmpty(dataIds)) {
                return; // 跳过空集合，避免无效查询
            }
            Map<Long, String> names = handleDataNames(new ArrayList<>(dataIds), purpose);
            dataIdToNameMap.putAll(names);
        });
        return dataIdToNameMap;
    }
}