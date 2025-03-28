package cn.iocoder.yudao.module.statistic.controller.admin.stat.vo;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import lombok.Getter;
import lombok.Setter;


/**
 * @author Lilia
 * @Description 内容动态统计数据
 * @date 2025/3/22 03:16
 **/
@Getter
@Setter
public class ContentDynamicStatDataVO {

    private Long contentId;

    private String title;

    /**
     * 点赞数
     */
    private Long likeCount;

    /**
     * 评论数
     */
    private Long commentCount;

    /**
     * 收藏数
     */
    private Long favoriteCount;

    /**
     * 文章浏览数
     */
    private Long viewCount;

    public static ContentDynamicStatDataVO newInstance(CmsContentDO content) {
        ContentDynamicStatDataVO vo = new ContentDynamicStatDataVO();
        vo.setContentId(content.getId());
        vo.setTitle(content.getTitle());
        vo.setViewCount(content.getViewCount());
        vo.setFavoriteCount(content.getFavoriteCount());
        vo.setLikeCount(content.getLikeCount());
        vo.setCommentCount(content.getCommentCount());
        return vo;
    }
}
