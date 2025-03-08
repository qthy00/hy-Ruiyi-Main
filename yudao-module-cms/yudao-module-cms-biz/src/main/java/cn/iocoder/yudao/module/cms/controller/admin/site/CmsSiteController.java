package cn.iocoder.yudao.module.cms.controller.admin.site;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.service.publish.CmsPublishService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import freemarker.template.TemplateException;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.site.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;


/**
 * @author Lilia
 * @Description
 * @date 2024/4/13 10:11
 **/
@Tag(name = "管理后台 - 网站管理")
@RestController
@RequestMapping("/cms/site")
@Validated
public class CmsSiteController {

    @Resource
    private CmsSiteService siteService;

    @Resource
    private CmsPublishPipeService publishPipeService;

    @Resource
    private CmsPublishService publishService;
    /**
     * 获取当前站点数据
     *
     * @apiNote 读取request.header['CurrentSite']中的siteId，如果无header或无站点则取数据库第一条站点数据
     */
    @GetMapping("/getCurrentSite")
    @Operation(summary = "获取当前站点数据")
    @PreAuthorize("@ss.hasPermission('cms:site:query')")
    public CommonResult<Map<String, Object>> getCurrentSite() {
        CmsSiteDO site = siteService.getCurrentSite(ServletUtils.getCurrentSite());
        return success(Map.of("siteId", site.getId(), "siteName", site.getName()));
    }

    /**
     * 设置当前站点
     *
     * @param siteId 站点ID
     * @return
     */
    @PostMapping("/setCurrentSite/{siteId}")
    @Operation(summary = "设置当前站点")
    @PreAuthorize("@ss.hasPermission('cms:site:update')")
    public CommonResult<Map<String, Object>> setCurrentSite(@PathVariable("siteId") Long siteId) {
        CmsSiteDO site = siteService.getSite(siteId);
        return success(Map.of("siteId", site.getId(), "siteName", site.getName()));
    }


    @GetMapping("/page")
    @Operation(summary = "查询站点数据列表")
    @PreAuthorize("@ss.hasPermission('cms:site:query')")
    public CommonResult<PageResult<CmsSiteRespVO>> getSitePage(@Valid CmsSitePageReqVO pageReqVO) {
        PageResult<CmsSiteDO> pageResult = siteService.getSitePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsSiteRespVO.class));
    }


    @PostMapping("/create")
    @Operation(summary = "创建网站管理")
    @PreAuthorize("@ss.hasPermission('cms:site:create')")
    public CommonResult<Long> createSite(@Valid @RequestBody CmsSiteSaveReqVO createReqVO) {
        return success(siteService.createSite(createReqVO));
    }


    @PutMapping("/update")
    @Operation(summary = "更新网站管理")
    @PreAuthorize("@ss.hasPermission('cms:site:update')")
    public CommonResult<Boolean> updateSite(@Valid @RequestBody CmsSiteSaveReqVO updateReqVO) {
        siteService.updateSite(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除网站管理")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:site:delete')")
    public CommonResult<Boolean> deleteSite(@RequestParam("id") Long id) {
        siteService.deleteSite(id);
        return success(true);
    }



    @GetMapping("/get")
    @Operation(summary = "获取站点详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:site:query')")
    public CommonResult<CmsSiteRespVO> getSite(@RequestParam("id") Long id) {
        CmsSiteDO site = siteService.getSite(id);
        CmsSiteRespVO respVO = BeanUtils.toBean(site, CmsSiteRespVO.class);
        // 发布通道数据
        List<CmsPublishPipePropVO> publishPipeProps = publishPipeService.getPublishPipeProps(site.getId(),
                CmsPublishPipeProp.PublishPipePropUseType.Site, site.getPublishPipeProps());
        respVO.setPublishPipeData(publishPipeProps);
        return success(respVO);
    }



    @GetMapping("/export-excel")
    @Operation(summary = "导出网站管理 Excel")
    @PreAuthorize("@ss.hasPermission('cms:site:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportSiteExcel(@Valid CmsSitePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsSiteDO> list = siteService.getSitePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "网站管理.xls", "数据", CmsSiteRespVO.class,
                        BeanUtils.toBean(list, CmsSiteRespVO.class));
    }

    @GetMapping("/default_template")
    @Operation(summary = "获取站点默认模板配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:site:query')")
    public CommonResult<CmsSiteDefaultTemplateVO> getDefaultTemplates(@RequestParam("id") Long id) {
        CmsSiteDO site = siteService.getSite(id);
        if (site == null) {
            return error(3_001_002, "无站点数据");
        }
        CmsSiteDefaultTemplateVO respVO = new CmsSiteDefaultTemplateVO();
        // 发布通道数据
        List<CmsPublishPipePropVO> publishPipeProps = publishPipeService.getPublishPipeProps(site.getId(),
                CmsPublishPipeProp.PublishPipePropUseType.Site, site.getPublishPipeProps());
        respVO.setPublishPipeProps(publishPipeProps);
        return success(respVO);
    }



    @GetMapping("/extends")
    @Operation(summary = "获取站点扩展配置数据")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:site:query')")
    public CommonResult<Map<String, Object>> getSiteExtends(@RequestParam("id") Long id) {
        CmsSiteDO site = siteService.getSite(id);
        Map<String, Object> respVO = ConfigPropertyUtils.parseConfigProps(site.getConfigProps(), CmsPropertyService.UseType.Site);
        respVO.put("PreviewPrefix", SiteUtils.getResourcePreviewPrefix(site));
        return success(respVO);
    }


    @PostMapping("/extends/{siteId}")
    @Operation(summary = "保存站点扩展配置数据")
    @PreAuthorize("@ss.hasPermission('cms:site:update')")
    @Parameter(name = "siteId", description = "编号", required = true)
    @Parameter(name = "configs", description = "属性", required = true)
    public CommonResult<Boolean> updateSiteExtends(@PathVariable("siteId") Long siteId,
                                                   @RequestBody Map<String, String> configs) {
        siteService.updateSiteExtend(siteId, configs);
        return success(true);
    }


    @PostMapping("/publish")
    @Operation(summary = "发布站点")
    @PreAuthorize("@ss.hasPermission('cms:site:publish')")
    public CommonResult<String> publishSite(@Valid @RequestBody CmsPublishSiteReqVO reqVO) throws TemplateException, IOException {
        CmsSiteDO site = siteService.getSite(reqVO.getId());
        if(!reqVO.getPublishIndex()){
            AsyncTask task = publishService.publishAll(site, reqVO.getContentStatus());
            return success(task.getTaskId());
        }
        publishService.publishSiteIndex(site);
        return success("");
    }
}