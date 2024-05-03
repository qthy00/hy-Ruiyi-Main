package cn.iocoder.yudao.module.member.dal.mysql.expconfig;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.expconfig.ExpConfigDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.member.controller.admin.expconfig.vo.*;

/**
 * 指定行为，获取奖励配置表 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface ExpConfigMapper extends BaseMapperX<ExpConfigDO> {

    default PageResult<ExpConfigDO> selectPage(ExpConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ExpConfigDO>()
                .eqIfPresent(ExpConfigDO::getOpType, reqVO.getOpType())
                .eqIfPresent(ExpConfigDO::getLevelType, reqVO.getLevelType())
                .eqIfPresent(ExpConfigDO::getExp, reqVO.getExp())
                .eqIfPresent(ExpConfigDO::getDayLimit, reqVO.getDayLimit())
                .eqIfPresent(ExpConfigDO::getTotalLimit, reqVO.getTotalLimit())
                .eqIfPresent(ExpConfigDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ExpConfigDO::getCreateTime, reqVO.getCreateTime())
                .betweenIfPresent(ExpConfigDO::getDeletedTime, reqVO.getDeletedTime())
                .orderByDesc(ExpConfigDO::getId));
    }

}