package cn.iocoder.yudao.module.cms.controller.admin.content.vo.article;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 23:20
 **/
@Getter
@Setter
public class ArticleVO extends ContentVO {

    /**
     * 文章正文（html格式）
     */
    private String contentHtml;

    /**
     * 是否下载远程图片
     */
    private Boolean downloadRemoteImage;

    /**
     * 分页标题
     */
    private String pageTitles;

    /**
     * 文档格式
     */
    private String format;

    public static ArticleVO newInstance(CmsContentDO content, CmsArticleDO articleDetail) {
        ArticleVO vo = new ArticleVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(articleDetail)) {
            vo.setContentHtml(articleDetail.getContentHtml());
            vo.setDownloadRemoteImage(articleDetail.getDownloadRemoteImage());
            vo.setPageTitles(articleDetail.getPageTitles());
            vo.setFormat(articleDetail.getFormat());
        }
        return vo;
    }
}
