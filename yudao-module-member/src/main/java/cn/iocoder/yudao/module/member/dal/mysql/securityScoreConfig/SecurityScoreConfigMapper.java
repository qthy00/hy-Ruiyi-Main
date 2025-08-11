package cn.iocoder.yudao.module.member.dal.mysql.securityScoreConfig;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.securityScoreConfig.SecurityScoreConfigDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.member.controller.admin.securityScoreConfig.vo.*;

/**
 * 账户安全等级分值配置 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SecurityScoreConfigMapper extends BaseMapperX<SecurityScoreConfigDO> {

    default PageResult<SecurityScoreConfigDO> selectPage(SecurityScoreConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SecurityScoreConfigDO>()
                .eqIfPresent(SecurityScoreConfigDO::getCode, reqVO.getCode())
                .eqIfPresent(SecurityScoreConfigDO::getEnabled, reqVO.getEnabled())
                .likeIfPresent(SecurityScoreConfigDO::getName, reqVO.getName())
                .eqIfPresent(SecurityScoreConfigDO::getScore, reqVO.getScore())
                .eqIfPresent(SecurityScoreConfigDO::getSort, reqVO.getSort())
                .eqIfPresent(SecurityScoreConfigDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(SecurityScoreConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SecurityScoreConfigDO::getId));
    }

}