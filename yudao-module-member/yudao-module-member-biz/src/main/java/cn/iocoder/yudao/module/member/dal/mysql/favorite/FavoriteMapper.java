package cn.iocoder.yudao.module.member.dal.mysql.favorite;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.FavoritePageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.favorite.FavoriteDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户收藏表 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface FavoriteMapper extends BaseMapperX<FavoriteDO> {

    default PageResult<FavoriteDO> selectPage(FavoritePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FavoriteDO>()
                .eqIfPresent(FavoriteDO::getUserId, reqVO.getUserId())
                .eqIfPresent(FavoriteDO::getType, reqVO.getType())
                .eqIfPresent(FavoriteDO::getDataId, reqVO.getDataId())
                .betweenIfPresent(FavoriteDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(FavoriteDO::getId));
    }

    @Delete("DELETE FROM `member_favorites` WHERE `data_id` = #{dataId} AND `type` = #{type} AND `user_id` = #{userId}")
    void deleteFavoriteByDataId(@Param("dataId") Long dataId, @Param("type") String type, @Param("userId") Long userId);
}