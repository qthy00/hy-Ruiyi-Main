package cn.iocoder.yudao.module.cms.controller.admin.content.vo.article;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentApiVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import lombok.Data;

import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 22:55
 **/
@Data
public class ArticleApiVO extends ContentApiVO {

    private String contentHtml;

    public static ArticleApiVO newInstance(CmsContentDO cmsContent, CmsArticleDO articleDetail) {
        ArticleApiVO vo = new ArticleApiVO();
        vo.initByContent(cmsContent, false);
        if (Objects.nonNull(articleDetail)) {
            vo.setContentHtml(articleDetail.getContentHtml());
        }
        return vo;
    }
}
