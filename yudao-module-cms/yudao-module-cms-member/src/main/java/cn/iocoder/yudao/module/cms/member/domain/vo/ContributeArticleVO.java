package cn.iocoder.yudao.module.cms.member.domain.vo;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Lilia
 * @Description 投稿文章数据
 * @date 2025/3/8 07:42
 **/
@Getter
@Setter
public class ContributeArticleVO {

    private Long contentId;

    private Long catalogId;

    private String title;

    private String summary;

    private List<Long> tags;

    private String logo;

    private String logoSrc;

    private String contentHtml;

    public static ContributeArticleVO newInstance(CmsContentDO content, CmsArticleDO articleDetail) {
        ContributeArticleVO vo = new ContributeArticleVO();
        vo.setContentId(content.getId());
        vo.setCatalogId(content.getCatalogId());
        vo.setTitle(content.getTitle());
        vo.setSummary(content.getSummary());
        vo.setTags(content.getTags());
        if (StrUtils.isNotEmpty(content.getImages())) {
            vo.setLogo(content.getImages().get(0));
        }
        vo.setContentHtml(articleDetail.getContentHtml());
        return vo;
    }
}
