package cn.iocoder.yudao.module.member.dal.mysql.deletion;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.deletion.MemberDeletionDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.member.controller.admin.deletion.vo.*;

/**
 * 会员注销日志 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface MemberDeletionMapper extends BaseMapperX<MemberDeletionDO> {

    default PageResult<MemberDeletionDO> selectPage(MemberDeletionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberDeletionDO>()
                .eqIfPresent(MemberDeletionDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MemberDeletionDO::getDeletedAt, reqVO.getDeletedAt())
                .eqIfPresent(MemberDeletionDO::getReason, reqVO.getReason())
                .eqIfPresent(MemberDeletionDO::getRemark, reqVO.getRemark())
                .eqIfPresent(MemberDeletionDO::getIp, reqVO.getIp())
                .betweenIfPresent(MemberDeletionDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MemberDeletionDO::getId));
    }

}