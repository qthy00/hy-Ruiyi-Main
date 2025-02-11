package cn.iocoder.yudao.module.member.dal.mysql.like;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikePageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.like.LikeDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户点赞表 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface LikeMapper extends BaseMapperX<LikeDO> {

    default PageResult<LikeDO> selectPage(LikePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LikeDO>()
                .eqIfPresent(LikeDO::getUserId, reqVO.getUserId())
                .eqIfPresent(LikeDO::getType, reqVO.getType())
                .eqIfPresent(LikeDO::getDataId, reqVO.getDataId())
                .betweenIfPresent(LikeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(LikeDO::getId));
    }

    @Delete("DELETE FROM `member_like` WHERE `data_id` = #{dataId} AND `type` = #{type} AND `user_id` = #{loginUserId}")
    void deleteLikeByDataId(Long dataId, Integer type, Long loginUserId);

    default List<LikeDO> selectListByUserId(List<Integer> type, Long userId){
        return selectList(new LambdaQueryWrapperX<LikeDO>()
                .in(LikeDO::getType, type)
                .eq(LikeDO::getUserId, userId)
                .orderByDesc(LikeDO::getId));
    }
}