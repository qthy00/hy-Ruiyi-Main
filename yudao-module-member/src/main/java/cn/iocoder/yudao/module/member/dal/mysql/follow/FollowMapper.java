package cn.iocoder.yudao.module.member.dal.mysql.follow;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.follow.vo.FollowPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.follow.FollowDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户关注表 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface FollowMapper extends BaseMapperX<FollowDO> {

    default PageResult<FollowDO> selectPage(FollowPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FollowDO>()
                .eqIfPresent(FollowDO::getUerId, reqVO.getUid())
                .eqIfPresent(FollowDO::getTopicId, reqVO.getTopicId())
                .eqIfPresent(FollowDO::getMemberId, reqVO.getMemberId())
                .eqIfPresent(FollowDO::getType, reqVO.getType())
                .betweenIfPresent(FollowDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(FollowDO::getId));
    }

    default List<FollowDO> selectListByUerId(Long userId){
        return selectList(new LambdaQueryWrapperX<FollowDO>()
                .eq(FollowDO::getUerId, userId));
    }


}