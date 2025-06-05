package cn.iocoder.yudao.module.cms.member.domain.vo;

import cn.iocoder.yudao.framework.common.util.collection.ArrayUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description 会员收藏内容数据VO
 * @date 2025/3/8 07:42
 **/
@Getter
@Setter
public class FavoriteContentVO {

    private Long contentId;

    private Long siteId;

    private Long catalogId;

    private String contentType;

    private String title;

    private String shortTitle;

    private String subTitle;

    private String logo;

    private List<String> images;

    private String summary;

    private LocalDateTime publishDate;

    private String source;

    private String sourceUrl;

    private Long topFlag;

    private List<Long> tags;

    private String[] keywords;

    private Long likeCount;

    private Long commentCount;

    private Long favoriteCount;

    private Long viewCount;

    public static FavoriteContentVO newInstance(CmsContentDO content) {
        FavoriteContentVO vo = new FavoriteContentVO();
        vo.setContentId(content.getId());
        vo.setSiteId(content.getSiteId());
        vo.setCatalogId(content.getCatalogId());
        vo.setContentType(content.getContentType());
        vo.setTitle(content.getTitle());
        vo.setShortTitle(content.getShortTitle());
        vo.setSubTitle(content.getSubTitle());
        vo.setImages(content.getImages());
        vo.setLogo(ArrayUtils.firstOrElse(content.getImages(), StringUtils.EMPTY));
        vo.setSummary(content.getSummary());
        vo.setPublishDate(content.getPublishDate());
        vo.setTopFlag(content.getTopFlag());
        vo.setSource(content.getSource());
        vo.setSourceUrl(content.getSourceUrl());
        vo.setTags(content.getTags());
        vo.setKeywords(content.getKeywords());
        vo.setLikeCount(content.getLikeCount());
        vo.setCommentCount(content.getCommentCount());
        vo.setFavoriteCount(content.getFavoriteCount());
        vo.setViewCount(content.getViewCount());
        return vo;
    }
}
