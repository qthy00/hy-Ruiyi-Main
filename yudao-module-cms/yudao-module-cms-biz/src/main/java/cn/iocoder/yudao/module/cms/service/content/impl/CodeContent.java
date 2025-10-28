package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.iocoder.yudao.framework.common.util.html.HtmlUtil;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.code.CmsCodeDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.content.code.CmsCodeService;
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
public class CodeContent extends AbstractContent<CmsCodeDO>{

    private CmsCodeService codeService;

    private CmsResourceService resourceService;

    public CmsCodeService getCodeService() {
        if (Objects.isNull(this.codeService)) {
            this.codeService = SpringUtils.getBean(CmsCodeService.class);
        }
        return this.codeService;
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
        CmsCodeDO code = this.getExtendEntity();
        code.setContentId(this.getContentEntity().getId());
        code.setSiteId(this.getContentEntity().getSiteId());
        processCodeContent(code);
        this.getCodeService().dao().save(code);
    }

    @Override
    protected void save0() {
        // 非映射内容或标题内容修改文章详情
        if (!this.hasExtendEntity()) {
            this.getCodeService().dao().removeById(this.getContentEntity().getId());
            return;
        }
        CmsCodeDO code = this.getExtendEntity();
        processCodeContent(code);
        this.getCodeService().dao().saveOrUpdate(code);
    }

    /**
     * 处理文章内容，包括内部链接、远程图片下载和封面图片设置
     */
    private void processCodeContent(CmsCodeDO code) {
        // 处理内部链接
        String contentHtml = ResourceUtils.dealHtmlInternalUrl(code.getDetail());

        // 处理文章正文远程图片
        if (YesOrNo.isYes(code.getDownloadRemoteImage())) {
            AsyncTaskManager.setTaskPercent(90);
            contentHtml = this.getResourceService().downloadRemoteImages(contentHtml, this.getSite());
        }
        code.setDetail(contentHtml);

        // 正文首图作为logo
        if (StrUtils.isEmpty(this.getContentEntity().getImages())
                && AutoArticleLogo.getValue(this.getSite().getConfigProps())) {
            String firstImage = this.getFirstImage(code.getDetail());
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
            this.getCodeService().dao()
                    .deleteByIdAndBackup(this.getExtendEntity(), this.getOperatorUName());
        }
    }





    @Override
    public void copyTo0(CmsContentDO newContent, Integer copyType) {
        if (this.hasExtendEntity() && ContentCopyType.isIndependence(copyType)) {
            CmsCodeDO newCode = new CmsCodeDO();
            BeanUtils.copyProperties(this.getExtendEntity(), newCode, "contentId");
            newCode.setContentId(newContent.getId());
            this.getCodeService().dao().save(newCode);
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
