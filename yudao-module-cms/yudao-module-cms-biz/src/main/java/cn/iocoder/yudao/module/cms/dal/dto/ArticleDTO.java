package cn.iocoder.yudao.module.cms.dal.dto;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import lombok.Data;
import org.springframework.beans.BeanUtils;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 22:45
 **/
@Data
public class ArticleDTO extends ContentDTO {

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

    public static ArticleDTO newInstance(CmsContentDO content, CmsArticleDO articleDetail, boolean preview) {
        ArticleDTO dto = new ArticleDTO();
        dto.initByContent(content, preview);
        BeanUtils.copyProperties(articleDetail, dto);
        return dto;
    }

}

