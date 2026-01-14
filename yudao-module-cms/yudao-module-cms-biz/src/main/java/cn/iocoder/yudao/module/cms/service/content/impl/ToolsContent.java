package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import org.springframework.beans.BeanUtils;

import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 20:50
 **/


public class ToolsContent extends AbstractContent<CmsToolsDO>{

    private CmsToolsService toolsService;

    private  CmsResourceService resourceService;

    public CmsToolsService getToolsService() {
        if (Objects.isNull(this.toolsService)) {
            this.toolsService = SpringUtils.getBean(CmsToolsService.class);
        }
        return this.toolsService;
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
        CmsToolsDO tools = this.getExtendEntity();
        tools.setContentId(this.getContentEntity().getId());
        tools.setSiteId(this.getContentEntity().getSiteId());
        this.getToolsService().dao().save(tools);
    }

    @Override
    protected void save0() {
        // 非映射内容或标题内容修改文章详情
        if (!this.hasExtendEntity()) {
            this.getToolsService().dao().removeById(this.getContentEntity().getId());
            return;
        }
        CmsToolsDO tools = this.getExtendEntity();
        //processToolsContent(tools);
        this.getToolsService().dao().saveOrUpdate(tools);
    }

    /**
     * 处理工具属性设置
     */
    private void processToolsContent(CmsToolsDO tools) {
    //    如果版本更新，则备份旧版本

    }



    @Override
    protected void delete0() {
        if (this.hasExtendEntity()) {
            this.getToolsService().dao()
                    .deleteByIdAndBackup(this.getExtendEntity(), this.getOperatorUName());
        }
    }


    @Override
    public void copyTo0(CmsContentDO newContent, Integer copyType) {
        if (this.hasExtendEntity() && ContentCopyType.isIndependence(copyType)) {
            CmsToolsDO newTool = new CmsToolsDO();
            BeanUtils.copyProperties(this.getExtendEntity(), newTool, "contentId", "siteId");
            newTool.setContentId(newContent.getId());
            newTool.setSiteId(newContent.getSiteId());
            this.getToolsService().dao().save(newTool);
        }
    }

    @Override
    public String getOperatorUName() {
        return super.getOperatorUName();
    }

    @Override
    public void moveTo0() {}
}
