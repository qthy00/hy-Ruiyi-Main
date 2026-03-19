package cn.iocoder.yudao.module.member.dal.mysql.tool;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.tool.MemberToolAccessDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.member.controller.admin.tool.vo.*;

import java.util.List;

/**
 * 用户工具访问记录 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface MemberToolAccessMapper extends BaseMapperX<MemberToolAccessDO> {

    default PageResult<MemberToolAccessDO> selectPage(MemberToolAccessPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberToolAccessDO>()
                .eqIfPresent(MemberToolAccessDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(MemberToolAccessDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MemberToolAccessDO::getToolId, reqVO.getToolId())
                .eqIfPresent(MemberToolAccessDO::getAccessType, reqVO.getAccessType())
                .eqIfPresent(MemberToolAccessDO::getRemainingUses, reqVO.getRemainingUses())
                .eqIfPresent(MemberToolAccessDO::getExpiredAt, reqVO.getExpiredAt())
                .betweenIfPresent(MemberToolAccessDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MemberToolAccessDO::getId));
    }

    default List<MemberToolAccessDO> selectListByUserIdAndSiteId(Long userId, Long siteId) {
        return selectList(new LambdaQueryWrapperX<MemberToolAccessDO>()
                .eq(MemberToolAccessDO::getUserId, userId)
                .eq(MemberToolAccessDO::getSiteId, siteId)
                .orderByDesc(MemberToolAccessDO::getId));
    }

}