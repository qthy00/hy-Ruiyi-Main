package cn.iocoder.yudao.module.member.service.favorite;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.FavoritePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.FavoriteSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.favorite.FavoriteDO;
import cn.iocoder.yudao.module.member.dal.mysql.favorite.FavoriteMapper;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.FAVORITE_NOT_EXISTS;

/**
 * 用户收藏表 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {


    private final FavoriteMapper favoriteMapper;





    @Override
    public Long createFavorite(FavoriteSaveReqVO createReqVO) {
        // 插入
        FavoriteDO favorite = BeanUtils.toBean(createReqVO, FavoriteDO.class);
        favoriteMapper.insert(favorite);
        // 返回
        return favorite.getId();
    }

    @Override
    public void updateFavorite(FavoriteSaveReqVO updateReqVO) {
        // 校验存在
        validateFavoriteExists(updateReqVO.getId());
        // 更新
        FavoriteDO updateObj = BeanUtils.toBean(updateReqVO, FavoriteDO.class);
        favoriteMapper.updateById(updateObj);
    }

    @Override
    public void deleteFavorite(Long id) {
        // 校验存在
        validateFavoriteExists(id);
        // 删除
        favoriteMapper.deleteById(id);
    }

    private void validateFavoriteExists(Long id) {
        if (favoriteMapper.selectById(id) == null) {
            throw exception(FAVORITE_NOT_EXISTS);
        }
    }

    @Override
    public FavoriteDO getFavorite(Long id) {
        return favoriteMapper.selectById(id);
    }

    @Override
    public PageResult<FavoriteDO> getFavoritePage(FavoritePageReqVO pageReqVO) {


        return favoriteMapper.selectPage(pageReqVO);
    }





    @Override
    public void deleteFavoriteByDataId(Long dataId, String type, Long loginUserId) {
        favoriteMapper.deleteFavoriteByDataId(dataId, type, loginUserId);
    }

    @Override
    public Boolean getCollectStatus(Long dataId, String type, Long loginUserId) {
        FavoriteDO favoriteDO = favoriteMapper.selectOne(
                FavoriteDO::getDataId, dataId,
                FavoriteDO::getType, type,
                FavoriteDO::getUserId, loginUserId);
        return favoriteDO != null;
    }

    @Override
    public PageResult<FavoriteDO> selectPageByQuery(PageParam pageParam, LambdaQueryWrapperX<FavoriteDO> wrapper) {
        return favoriteMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<FavoriteDO> getMemberFavorites(Long memberId, Long siteId, String dataType, Long offset, Integer limit) {
        LambdaQueryWrapperX<FavoriteDO> wrapper = new LambdaQueryWrapperX<FavoriteDO>()
                .eq(FavoriteDO::getUserId, memberId)
                .eq(FavoriteDO::getType, dataType)
                .eq(FavoriteDO::getSiteId, siteId)
                .ltIfPresent(FavoriteDO::getDataId, offset)
                .orderByDesc(FavoriteDO::getDataId);

        // 安全地拼接 limit
        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }

        return favoriteMapper.selectList(wrapper);
    }


}