package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.iocoder.yudao.framework.common.util.html.HtmlUtil;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.content.application.CmsApplicationService;
import cn.iocoder.yudao.module.cms.service.property.impl.AutoArticleLogo;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.utils.ResourceUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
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
public class ApplicationContent extends AbstractContent<CmsApplicationDO>{

    private CmsApplicationService applicationService;

    private CmsResourceService resourceService;

    public CmsApplicationService getApplicationService() {
        if (Objects.isNull(this.applicationService)) {
            this.applicationService = SpringUtils.getBean(CmsApplicationService.class);
        }
        return this.applicationService;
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
        CmsApplicationDO application = this.getExtendEntity();
        application.setContentId(this.getContentEntity().getId());
        application.setSiteId(this.getContentEntity().getSiteId());
        processApplicationContent(application);
        this.getApplicationService().dao().save(application);
    }

    @Override
    protected void save0() {
        // 非映射内容或标题内容修改文章详情
        if (!this.hasExtendEntity()) {
            this.getApplicationService().dao().removeById(this.getContentEntity().getId());
            return;
        }
        CmsApplicationDO application = this.getExtendEntity();
        processApplicationContent(application);
        this.getApplicationService().dao().saveOrUpdate(application);
    }

    /**
     * 处理文章内容，包括内部链接、远程图片下载和封面图片设置
     */
    private void processApplicationContent(CmsApplicationDO application) {
        // 处理内部链接
        String contentHtml = ResourceUtils.dealHtmlInternalUrl(application.getContentHtml());

        // 处理文章正文远程图片
        if (YesOrNo.isYes(application.getDownloadRemoteImage())) {
            AsyncTaskManager.setTaskPercent(90);
            contentHtml = this.getResourceService().downloadRemoteImages(contentHtml, this.getSite());
        }
        application.setContentHtml(contentHtml);

        // 正文首图作为logo
        if (StrUtils.isEmpty(this.getContentEntity().getImages())
                && AutoArticleLogo.getValue(this.getSite().getConfigProps())) {
            String firstImage = this.getFirstImage(application.getContentHtml());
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
            this.getApplicationService().dao()
                    .deleteByIdAndBackup(this.getExtendEntity(), this.getOperatorUName());
        }
    }





    @Override
    public void copyTo0(CmsContentDO newContent, Integer copyType) {
        if (this.hasExtendEntity() && ContentCopyType.isIndependence(copyType)) {
            CmsApplicationDO newApplication = new CmsApplicationDO();
            BeanUtils.copyProperties(this.getExtendEntity(), newApplication, "contentId");
            newApplication.setContentId(newContent.getId());
            this.getApplicationService().dao().save(newApplication);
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
