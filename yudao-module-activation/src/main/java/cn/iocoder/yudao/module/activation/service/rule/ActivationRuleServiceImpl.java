package cn.iocoder.yudao.module.activation.service.rule;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.activation.controller.admin.rule.vo.ActivationRulePageReqVO;
import cn.iocoder.yudao.module.activation.controller.admin.rule.vo.ActivationRuleSaveReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.rule.ActivationRuleDO;
import cn.iocoder.yudao.module.activation.dal.mysql.rule.ActivationRuleMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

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

}