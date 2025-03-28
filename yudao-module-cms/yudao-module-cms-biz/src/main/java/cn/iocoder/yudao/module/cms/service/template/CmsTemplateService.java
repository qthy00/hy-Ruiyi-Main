package cn.iocoder.yudao.module.cms.service.template;

import java.io.File;
import java.io.IOException;
import java.util.*;

import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.template.ITemplateType;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.template.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.template.CmsTemplateDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 模板管理 Service 接口
 *
 * @author Lilia
 */
public interface CmsTemplateService {

    /**
     * 创建模板管理
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTemplate(@Valid CmsTemplateSaveReqVO createReqVO) throws IOException;

    /**
     * 更新模板管理
     *
     * @param updateReqVO 更新信息
     */
    void updateTemplate(@Valid CmsTemplateSaveReqVO updateReqVO) throws IOException;

    /**
     * 删除模板管理
     *
     * @param id 编号
     */
    void deleteTemplate(Long id);
    void deleteTemplates(List<Long> ids, Long siteId) throws IOException;
    /**
     * 清理区块缓存
     *
     * @param ids 编号组
     */
    void clearIncludeCache(List<Long> ids, Long siteId);
    /**
     * 获得模板管理
     *
     * @param id 编号
     * @return 模板管理
     */
    CmsTemplateDO getTemplate(Long id, Long siteId);

    /**
     * 获得模板管理分页
     *
     * @param pageReqVO 分页查询
     * @return 模板管理分页
     */
    PageResult<CmsTemplateDO> getTemplatePage(CmsTemplatePageReqVO pageReqVO);

    File getTemplateFile(CmsTemplateDO template);

    void updateTemplateContent(@Valid CmsTemplateSaveReqVO updateReqVO) throws IOException;


    File findTemplateFile(CmsSiteDO site, String template, String publishPipeCode);

    ITemplateType getTemplateType(String typeId);
    /**
     * 清理站点所有模板静态化缓存
     *
     * @param siteId 站点ID
     * @param sitePath 站点目录
     */
    void clearSiteAllTemplateStaticContentCache(Long siteId, String sitePath);

    /**
     * 获取模板静态化内容缓存，主要区块模板使用
     *
     * @param templateKey 相对resourceRoot路径
     */
    String getTemplateStaticContentCache(String templateKey);
    /**
     * 缓存模板静态化内容
     *
     * @param templateKey 相对resourceRoot路径
     */
    void setTemplateStaticContentCache(String templateKey, String staticContent);

    Long selectCountBySiteId(Long siteId);

    void deleteByQuery(LambdaQueryWrapper<CmsTemplateDO> wrapper);
}