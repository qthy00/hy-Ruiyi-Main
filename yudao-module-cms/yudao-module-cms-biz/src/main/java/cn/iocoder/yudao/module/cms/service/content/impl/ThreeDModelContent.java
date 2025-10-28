package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.iocoder.yudao.framework.common.util.html.HtmlUtil;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.threeD.Cms3dModelDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.content.threeD.Cms3dModelService;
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
public class ThreeDModelContent extends AbstractContent<Cms3dModelDO>{

    private Cms3dModelService threeDModelService;

    private CmsResourceService resourceService;

    public Cms3dModelService get3dModelService() {
        if (Objects.isNull(this.threeDModelService)) {
            this.threeDModelService = SpringUtils.getBean(Cms3dModelService.class);
        }
        return this.threeDModelService;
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
        Cms3dModelDO threeDModel = this.getExtendEntity();
        threeDModel.setContentId(this.getContentEntity().getId());
        threeDModel.setSiteId(this.getContentEntity().getSiteId());
        process3dModelContent(threeDModel);
        this.get3dModelService().dao().save(threeDModel);
    }

    @Override
    protected void save0() {
        // 非映射内容或标题内容修改文章详情
        if (!this.hasExtendEntity()) {
            this.get3dModelService().dao().removeById(this.getContentEntity().getId());
            return;
        }
        Cms3dModelDO threeDModel = this.getExtendEntity();
        process3dModelContent(threeDModel);
        this.get3dModelService().dao().saveOrUpdate(threeDModel);
    }

    /**
     * 处理文章内容，包括内部链接、远程图片下载和封面图片设置
     */
    private void process3dModelContent(Cms3dModelDO threeDModel) {
        // 处理内部链接
        String contentHtml = ResourceUtils.dealHtmlInternalUrl(threeDModel.getDetail());

        // 处理文章正文远程图片
        if (YesOrNo.isYes(threeDModel.getDownloadRemoteImage())) {
            AsyncTaskManager.setTaskPercent(90);
            contentHtml = this.getResourceService().downloadRemoteImages(contentHtml, this.getSite());
        }
        threeDModel.setDetail(contentHtml);

        // 正文首图作为logo
        if (StrUtils.isEmpty(this.getContentEntity().getImages())
                && AutoArticleLogo.getValue(this.getSite().getConfigProps())) {
            String firstImage = this.getFirstImage(threeDModel.getDetail());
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
            this.get3dModelService().dao()
                    .deleteByIdAndBackup(this.getExtendEntity(), this.getOperatorUName());
        }
    }





    @Override
    public void copyTo0(CmsContentDO newContent, Integer copyType) {
        if (this.hasExtendEntity() && ContentCopyType.isIndependence(copyType)) {
            Cms3dModelDO new3dModel = new Cms3dModelDO();
            BeanUtils.copyProperties(this.getExtendEntity(), new3dModel, "contentId");
            new3dModel.setContentId(newContent.getId());
            this.get3dModelService().dao().save(new3dModel);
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
