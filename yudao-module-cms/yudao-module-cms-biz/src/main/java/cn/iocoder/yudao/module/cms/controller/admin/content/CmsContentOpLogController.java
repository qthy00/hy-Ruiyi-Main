package cn.iocoder.yudao.module.cms.controller.admin.content;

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

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentOpLogDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentOpLogService;

@Tag(name = "管理后台 - 内容操作记录")
@RestController
@RequestMapping("/cms/content-op-log")
@Validated
public class CmsContentOpLogController {

    @Resource
    private CmsContentOpLogService contentOpLogService;

    @PostMapping("/create")
    @Operation(summary = "创建内容操作记录")
    @PreAuthorize("@ss.hasPermission('cms:content-op-log:create')")
    public CommonResult<Long> createContentOpLog(@Valid @RequestBody CmsContentOpLogSaveReqVO createReqVO) {
        return success(contentOpLogService.createContentOpLog(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新内容操作记录")
    @PreAuthorize("@ss.hasPermission('cms:content-op-log:update')")
    public CommonResult<Boolean> updateContentOpLog(@Valid @RequestBody CmsContentOpLogSaveReqVO updateReqVO) {
        contentOpLogService.updateContentOpLog(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除内容操作记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:content-op-log:delete')")
    public CommonResult<Boolean> deleteContentOpLog(@RequestParam("id") Long id) {
        contentOpLogService.deleteContentOpLog(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得内容操作记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:content-op-log:query')")
    public CommonResult<CmsContentOpLogRespVO> getContentOpLog(@RequestParam("id") Long id) {
        CmsContentOpLogDO contentOpLog = contentOpLogService.getContentOpLog(id);
        return success(BeanUtils.toBean(contentOpLog, CmsContentOpLogRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得内容操作记录分页")
    @PreAuthorize("@ss.hasPermission('cms:content-op-log:query')")
    public CommonResult<PageResult<CmsContentOpLogRespVO>> getContentOpLogPage(@Valid CmsContentOpLogPageReqVO pageReqVO) {
        PageResult<CmsContentOpLogDO> pageResult = contentOpLogService.getContentOpLogPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsContentOpLogRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出内容操作记录 Excel")
    @PreAuthorize("@ss.hasPermission('cms:content-op-log:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportContentOpLogExcel(@Valid CmsContentOpLogPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsContentOpLogDO> list = contentOpLogService.getContentOpLogPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "内容操作记录.xls", "数据", CmsContentOpLogRespVO.class,
                        BeanUtils.toBean(list, CmsContentOpLogRespVO.class));
    }

}