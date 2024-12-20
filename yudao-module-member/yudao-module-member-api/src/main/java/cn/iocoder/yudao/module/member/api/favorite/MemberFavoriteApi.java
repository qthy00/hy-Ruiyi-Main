package cn.iocoder.yudao.module.member.api.favorite;

/**
 * @author Lilia
 * @Description 用户收藏记录的 API 接口
 * @date 2024-12-20 0:09
 **/
public interface MemberFavoriteApi {

    /**
     * 收藏
     *
     * @param type 类型
     * @param dataId 帖子id
     */
    void addFavorite(Long dataId, Integer type);

    /**
     * 取消收藏
     *
     * @param type 类型
     * @param dataId 帖子id
     */
    void removeFavorite(Long dataId, Integer type);
}
