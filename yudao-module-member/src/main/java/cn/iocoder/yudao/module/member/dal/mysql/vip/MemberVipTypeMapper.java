package cn.iocoder.yudao.module.member.dal.mysql.vip;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.vip.MemberVipTypeDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.member.controller.admin.vip.vo.*;

/**
 * 会员VIP类型 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface MemberVipTypeMapper extends BaseMapperX<MemberVipTypeDO> {

    default PageResult<MemberVipTypeDO> selectPage(MemberVipTypePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberVipTypeDO>()
                .eqIfPresent(MemberVipTypeDO::getSiteId, reqVO.getSiteId())
                .likeIfPresent(MemberVipTypeDO::getName, reqVO.getName())
                .eqIfPresent(MemberVipTypeDO::getStatus, reqVO.getStatus())
                .orderByDesc(MemberVipTypeDO::getId));
    }

}