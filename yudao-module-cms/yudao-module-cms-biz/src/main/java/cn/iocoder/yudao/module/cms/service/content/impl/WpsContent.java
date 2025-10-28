package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.iocoder.yudao.framework.common.util.html.HtmlUtil;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.wps.CmsWpsDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.content.wps.CmsWpsService;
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
public class WpsContent extends AbstractContent<CmsWpsDO>{

    private CmsWpsService wpsService;

    private CmsResourceService resourceService;

    public CmsWpsService getWpsService() {
        if (Objects.isNull(this.wpsService)) {
            this.wpsService = SpringUtils.getBean(CmsWpsService.class);
        }
        return this.wpsService;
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
        CmsWpsDO wps = this.getExtendEntity();
        wps.setContentId(this.getContentEntity().getId());
        wps.setSiteId(this.getContentEntity().getSiteId());
        processWpsContent(wps);
        this.getWpsService().dao().save(wps);
    }

    @Override
    protected void save0() {
        // 非映射内容或标题内容修改文章详情
        if (!this.hasExtendEntity()) {
            this.getWpsService().dao().removeById(this.getContentEntity().getId());
            return;
        }
        CmsWpsDO wps = this.getExtendEntity();
        processWpsContent(wps);
        this.getWpsService().dao().saveOrUpdate(wps);
    }

    /**
     * 处理文章内容，包括内部链接、远程图片下载和封面图片设置
     */
    private void processWpsContent(CmsWpsDO wps) {
        // 处理内部链接
        String contentHtml = ResourceUtils.dealHtmlInternalUrl(wps.getDetail());

        // 处理文章正文远程图片
        if (YesOrNo.isYes(wps.getDownloadRemoteImage())) {
            AsyncTaskManager.setTaskPercent(90);
            contentHtml = this.getResourceService().downloadRemoteImages(contentHtml, this.getSite());
        }
        wps.setDetail(contentHtml);

        // 正文首图作为logo
        if (StrUtils.isEmpty(this.getContentEntity().getImages())
                && AutoArticleLogo.getValue(this.getSite().getConfigProps())) {
            String firstImage = this.getFirstImage(wps.getDetail());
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
            this.getWpsService().dao()
                    .deleteByIdAndBackup(this.getExtendEntity(), this.getOperatorUName());
        }
    }





    @Override
    public void copyTo0(CmsContentDO newContent, Integer copyType) {
        if (this.hasExtendEntity() && ContentCopyType.isIndependence(copyType)) {
            CmsWpsDO newWps = new CmsWpsDO();
            BeanUtils.copyProperties(this.getExtendEntity(), newWps, "contentId");
            newWps.setContentId(newContent.getId());
            this.getWpsService().dao().save(newWps);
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
