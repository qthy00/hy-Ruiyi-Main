package cn.iocoder.yudao.module.activation.dal.mysql.rule;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.activation.controller.admin.rule.vo.ActivationRulePageReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.rule.ActivationRuleDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 激活码规则配置 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ActivationRuleMapper extends BaseMapperX<ActivationRuleDO> {

    default PageResult<ActivationRuleDO> selectPage(ActivationRulePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ActivationRuleDO>()
                .likeIfPresent(ActivationRuleDO::getName, reqVO.getName())
                .eqIfPresent(ActivationRuleDO::getPurpose, reqVO.getPurpose())
                .eqIfPresent(ActivationRuleDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ActivationRuleDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ActivationRuleDO::getId));
    }

}