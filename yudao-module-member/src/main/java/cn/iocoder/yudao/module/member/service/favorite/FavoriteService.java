package cn.iocoder.yudao.module.member.service.favorite;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.FavoritePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.FavoriteSaveReqVO;
import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.MemberFavoritePageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.favorite.FavoriteDO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import java.util.List;

/**
 * 用户收藏表 Service 接口
 *
 * @author Lilia
 */
public interface FavoriteService {

    /**
     * 创建用户收藏表
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFavorite(@Valid FavoriteSaveReqVO createReqVO);

    /**
     * 更新用户收藏表
     *
     * @param updateReqVO 更新信息
     */
    void updateFavorite(@Valid FavoriteSaveReqVO updateReqVO);

    /**
     * 删除用户收藏表
     *
     * @param id 编号
     */
    void deleteFavorite(Long id);

    /**
     * 获得用户收藏表
     *
     * @param id 编号
     * @return 用户收藏表
     */
    FavoriteDO getFavorite(Long id);

    /**
     * 获得用户收藏表分页
     *
     * @param pageReqVO 分页查询
     * @return 用户收藏表分页
     */
    PageResult<FavoriteDO> getFavoritePage(FavoritePageReqVO pageReqVO);



    void deleteFavoriteByDataId(Long dataId, String type, Long userId);

    Boolean getCollectStatus(Long dataId, String type, Long userId);

    PageResult<FavoriteDO> selectPageByQuery(PageParam pageParam, LambdaQueryWrapperX<FavoriteDO> wrapper);

    /**
     * 获取指定用户收藏内容列表
     *
     * @param memberId
     * @param siteId
     * @param dataType
     * @param limit
     * @param offset
     * @return
     */
    List<FavoriteDO> getMemberFavorites(Long memberId, Long siteId,  String dataType, Long offset, Integer limit);
}