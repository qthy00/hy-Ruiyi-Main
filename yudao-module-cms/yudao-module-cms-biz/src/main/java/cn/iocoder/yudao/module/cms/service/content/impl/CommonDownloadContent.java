package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.iocoder.yudao.framework.common.util.html.HtmlUtil;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.download.CmsCommonDownloadDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.content.download.CmsCommonDownloadService;
import cn.iocoder.yudao.module.cms.service.property.impl.AutoArticleLogo;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.utils.ResourceUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/9 19:23
 **/
public class CommonDownloadContent extends AbstractContent<CmsCommonDownloadDO>{

    private CmsCommonDownloadService commonDownloadService;

    private CmsResourceService resourceService;

    public CmsCommonDownloadService getCommonDownloadService() {
        if (Objects.isNull(this.commonDownloadService)) {
            this.commonDownloadService = SpringUtils.getBean(CmsCommonDownloadService.class);
        }
        return this.commonDownloadService;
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
        CmsCommonDownloadDO commonDownload = this.getExtendEntity();
        commonDownload.setContentId(this.getContentEntity().getId());
        commonDownload.setSiteId(this.getContentEntity().getSiteId());
        processCommonDownloadContent(commonDownload);
        this.getCommonDownloadService().dao().save(commonDownload);
    }

    @Override
    protected void save0() {
        // 非映射内容或标题内容修改文章详情
        if (!this.hasExtendEntity()) {
            this.getCommonDownloadService().dao().removeById(this.getContentEntity().getId());
            return;
        }
        CmsCommonDownloadDO commonDownload = this.getExtendEntity();
        processCommonDownloadContent(commonDownload);
        this.getCommonDownloadService().dao().saveOrUpdate(commonDownload);
    }

    /**
     * 处理文章内容，包括内部链接、远程图片下载和封面图片设置
     */
    private void processCommonDownloadContent(CmsCommonDownloadDO commonDownload) {
        // 处理内部链接
        String contentHtml = ResourceUtils.dealHtmlInternalUrl(commonDownload.getDetail());

        // 处理文章正文远程图片
        AsyncTaskManager.setTaskPercent(90);
        contentHtml = this.getResourceService().downloadRemoteImages(contentHtml, this.getSite());

        commonDownload.setDetail(contentHtml);

        // 正文首图作为logo
        if (StrUtils.isEmpty(this.getContentEntity().getImages())
                && AutoArticleLogo.getValue(this.getSite().getConfigProps())) {
            String firstImage = this.getFirstImage(commonDownload.getDetail());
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
            return contentHtml;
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
            this.getCommonDownloadService().dao()
                    .deleteByIdAndBackup(this.getExtendEntity(), this.getOperatorUName());
        }
    }





    @Override
    public void copyTo0(CmsContentDO newContent, Integer copyType) {
        if (this.hasExtendEntity() && ContentCopyType.isIndependence(copyType)) {
            CmsCommonDownloadDO newCommonDownload = new CmsCommonDownloadDO();
            BeanUtils.copyProperties(this.getExtendEntity(), newCommonDownload, "contentId", "siteId");
            newCommonDownload.setContentId(newContent.getId());
            newCommonDownload.setSiteId(newContent.getSiteId());
            this.getCommonDownloadService().dao().save(newCommonDownload);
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
        return super.getFullText() + StringUtils.SPACE + HtmlUtil.clean(this.getExtendEntity().getDetail());
    }

    @Override
    public void moveTo0() {}
}
