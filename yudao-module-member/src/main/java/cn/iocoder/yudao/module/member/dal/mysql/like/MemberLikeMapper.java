package cn.iocoder.yudao.module.member.dal.mysql.like;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikePageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.like.MemberLikeDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户点赞表 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface MemberLikeMapper extends BaseMapperX<MemberLikeDO> {

    default PageResult<MemberLikeDO> selectPage(LikePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberLikeDO>()
                .eqIfPresent(MemberLikeDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MemberLikeDO::getDataType, reqVO.getType())
                .eqIfPresent(MemberLikeDO::getDataId, reqVO.getDataId())
                .betweenIfPresent(MemberLikeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MemberLikeDO::getId));
    }

    @Delete("DELETE FROM `member_like` WHERE `data_id` = #{dataId} AND `data_type` = #{type} AND `user_id` = #{loginUserId}")
    void deleteLikeByDataId(Long dataId, Integer type, Long loginUserId);

    default List<MemberLikeDO> selectListByUserId(List<Integer> type, Long userId){
        return selectList(new LambdaQueryWrapperX<MemberLikeDO>()
                .in(MemberLikeDO::getDataType, type)
                .eq(MemberLikeDO::getUserId, userId)
                .orderByDesc(MemberLikeDO::getId));
    }

}