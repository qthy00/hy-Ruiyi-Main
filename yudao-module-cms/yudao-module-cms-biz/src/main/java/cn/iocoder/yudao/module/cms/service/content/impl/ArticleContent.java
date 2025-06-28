package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.html.HtmlUtil;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.service.content.article.CmsArticleService;
import cn.iocoder.yudao.module.cms.service.property.impl.AutoArticleLogo;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.utils.ResourceUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 20:50
 **/


public class ArticleContent extends AbstractContent<CmsArticleDO>{

    private  CmsArticleService articleService;

    private  CmsResourceService resourceService;

    public CmsArticleService getArticleService() {
        if (Objects.isNull(this.articleService)) {
            this.articleService = SpringUtils.getBean(CmsArticleService.class);
        }
        return this.articleService;
    }

    public CmsResourceService getResourceService() {
        if (Objects.isNull(this.resourceService)) {
            this.resourceService = SpringUtils.getBean(CmsResourceService.class);
        }
        return this.resourceService;
    }

    @Override
    protected void add0() {
        if (!this.hasExtendEntity()) {
            return;
        }
        CmsArticleDO articleDetail = this.getExtendEntity();
        articleDetail.setContentId(this.getContentEntity().getId());
        articleDetail.setSiteId(this.getContentEntity().getSiteId());
        processArticleContent(articleDetail);
        this.getArticleService().dao().save(articleDetail);
    }

    @Override
    protected void save0() {
        // 非映射内容或标题内容修改文章详情
        if (!this.hasExtendEntity()) {
            this.getArticleService().dao().removeById(this.getContentEntity().getId());
            return;
        }
        CmsArticleDO articleDetail = this.getExtendEntity();
        processArticleContent(articleDetail);
        this.getArticleService().dao().saveOrUpdate(articleDetail);
    }

    /**
     * 处理文章内容，包括内部链接、远程图片下载和封面图片设置
     */
    private void processArticleContent(CmsArticleDO articleDetail) {

        // 处理内部链接
        //String contentHtml = ResourceUtils.dealHtmlInternalUrl(articleDetail.getContentHtml());
        String contentHtml = articleDetail.getContentHtml();

        // 处理文章正文远程图片
        if (YesOrNo.isYes(articleDetail.getDownloadRemoteImage())) {
            AsyncTaskManager.setTaskPercent(90);
            contentHtml = this.getResourceService().downloadRemoteImages(contentHtml, this.getSite());
        }
        articleDetail.setContentHtml(contentHtml);

        // 正文首图作为logo
        if (CollUtil.isEmpty(this.getContentEntity().getImages())
                && AutoArticleLogo.getValue(this.getSite().getConfigProps())) {
            String firstImage = this.getFirstImage(articleDetail.getContentHtml());
            if (Objects.nonNull(firstImage)) {
                this.getContentEntity().setImages(List.of(firstImage));
            }
        }
    }

    /**
     * 获取文章正文第一张图片地址
     */
    private String getFirstImage(String contentHtml) {
        if (StringUtils.isEmpty(contentHtml)) {
            return null;
        }
        Matcher matcher = ResourceUtils.ImgHtmlTagPattern.matcher(contentHtml);
        if (matcher.find()) {
            String imgSrc = matcher.group(1);
            if (StringUtils.isNotEmpty(imgSrc)) {
                return imgSrc;
            }
        }
        return null;
    }

    @Override
    protected void delete0() {
        if (this.hasExtendEntity()) {
            this.getArticleService().dao()
                    .deleteByIdAndBackup(this.getExtendEntity(), this.getOperatorUName());
        }
    }


    @Override
    public void copyTo0(CmsContentDO newContent, Integer copyType) {
        if (this.hasExtendEntity() && ContentCopyType.isIndependence(copyType)) {
            CmsArticleDO newArticleDetail = new CmsArticleDO();
            BeanUtils.copyProperties(this.getExtendEntity(), newArticleDetail, "contentId");
            newArticleDetail.setContentId(newContent.getId());
            this.getArticleService().dao().save(newArticleDetail);
        }
    }

    @Override
    public String getOperatorUName() {
        return super.getOperatorUName();
    }

    @Override
    public String getFullText() {
        if (this.getContentEntity().isLinkContent()) {
            return super.getFullText();
        }
        return super.getFullText() + StringUtils.SPACE + HtmlUtil.clean(this.getExtendEntity().getContentHtml());
    }

    @Override
    public void moveTo0() {}
}
