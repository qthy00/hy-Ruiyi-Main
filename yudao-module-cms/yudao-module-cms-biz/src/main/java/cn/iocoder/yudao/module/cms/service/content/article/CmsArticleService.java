package cn.iocoder.yudao.module.cms.service.content.article;

import cn.iocoder.yudao.framework.mybatis.core.service.HasDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsArticleDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.content.IArticleBodyFormat;

/**
 * 文章详情 Service 接口
 *
 * @author Lilia
 */
public interface CmsArticleService extends HasDAO<CmsArticleDAO> {

    CmsArticleDAO dao();

    IArticleBodyFormat getArticleBodyFormat(String format);

    void beforeSiteDelete(CmsSiteDO site);
}