package cn.iocoder.yudao.module.cms.service.content;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.service.HasDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsArticleDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsContentDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsArticleDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 文章详情 Service 接口
 *
 * @author Lilia
 */
public interface CmsArticleService extends HasDAO<CmsArticleDAO> {

    CmsArticleDAO dao();

    IArticleBodyFormat getArticleBodyFormat(String format);
    /**
     * 创建文章详情
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createArticle(@Valid CmsArticleSaveReqVO createReqVO);

    /**
     * 更新文章详情
     *
     * @param updateReqVO 更新信息
     */
    void updateArticle(@Valid CmsArticleSaveReqVO updateReqVO);

    /**
     * 删除文章详情
     *
     * @param id 编号
     */
    void deleteArticle(Long id);

    /**
     * 获得文章详情
     *
     * @param id 编号
     * @return 文章详情
     */
    CmsArticleDO getArticle(Long id);

    /**
     * 获得文章详情分页
     *
     * @param pageReqVO 分页查询
     * @return 文章详情分页
     */
    PageResult<CmsArticleDO> getArticlePage(CmsArticlePageReqVO pageReqVO);

    void afterContentEditorInit(ContentVO vo);

    void beforeSiteDelete(CmsSiteDO site);
}