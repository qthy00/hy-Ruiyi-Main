package cn.iocoder.yudao.module.cms.controller.admin.publishPipe;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import jodd.bean.BeanUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;

@Tag(name = "管理后台 - 发布通道")
@RestController
@RequestMapping("/cms/publish-pipe")
@Validated
public class CmsPublishPipeController {

    @Resource
    private CmsPublishPipeService publishPipeService;

    @PostMapping("/create")
    @Operation(summary = "创建发布通道")
    @PreAuthorize("@ss.hasPermission('cms:publish-pipe:create')")
    public CommonResult<Long> createPublishPipe(@Valid @RequestBody CmsPublishPipeSaveReqVO createReqVO) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(publishPipeService.createPublishPipe(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新发布通道")
    @PreAuthorize("@ss.hasPermission('cms:publish-pipe:update')")
    public CommonResult<Boolean> updatePublishPipe(@Valid @RequestBody CmsPublishPipeSaveReqVO updateReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        updateReqVO.setSiteId(siteId);
        publishPipeService.updatePublishPipe(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除发布通道")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:publish-pipe:delete')")
    public CommonResult<Boolean> deletePublishPipe(@RequestParam("id") Long id) {
        publishPipeService.deletePublishPipe(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得发布通道")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:publish-pipe:query')")
    public CommonResult<CmsPublishPipeRespVO> getPublishPipe(@RequestParam("id") Long id) {
        CmsPublishPipeDO publishPipe = publishPipeService.getPublishPipe(id);
        return success(BeanUtils.toBean(publishPipe, CmsPublishPipeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得发布通道分页")
    @PreAuthorize("@ss.hasPermission('cms:publish-pipe:query')")
    public CommonResult<PageResult<CmsPublishPipeRespVO>> getPublishPipePage(@Valid CmsPublishPipePageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<CmsPublishPipeDO> pageResult = publishPipeService.getPublishPipePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsPublishPipeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出发布通道 Excel")
    @PreAuthorize("@ss.hasPermission('cms:publish-pipe:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportPublishPipeExcel(@Valid CmsPublishPipePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsPublishPipeDO> list = publishPipeService.getPublishPipePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "发布通道.xls", "数据", CmsPublishPipeRespVO.class,
                        BeanUtils.toBean(list, CmsPublishPipeRespVO.class));
    }


    @GetMapping("/select-data")
    @Operation(summary = "获取当前站点发布通道选择器数据")
    @PreAuthorize("@ss.hasPermission('cms:publish-pipe:query')")
    public CommonResult<List<CmsSimplePublishPipeRespVO>> getSelectData() {
        Long siteId = ServletUtils.getCurrentSite();
        List<CmsPublishPipeDO> respVO = publishPipeService.getPublishPipeList(siteId);
        return success(BeanUtils.toBean(respVO, CmsSimplePublishPipeRespVO.class));
    }

}