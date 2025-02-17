package cn.iocoder.yudao.module.cms.controller.admin.model;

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

import cn.iocoder.yudao.module.cms.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.modelfield.CmsModelFieldDO;
import cn.iocoder.yudao.module.cms.service.model.CmsModelService;

@Tag(name = "管理后台 - 内容模型")
@RestController
@RequestMapping("/cms/model")
@Validated
public class CmsModelController {

    @Resource
    private CmsModelService modelService;

    @PostMapping("/create")
    @Operation(summary = "创建内容模型")
    @PreAuthorize("@ss.hasPermission('cms:model:create')")
    public CommonResult<Long> createModel(@Valid @RequestBody CmsModelSaveReqVO createReqVO) {
        return success(modelService.createModel(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新内容模型")
    @PreAuthorize("@ss.hasPermission('cms:model:update')")
    public CommonResult<Boolean> updateModel(@Valid @RequestBody CmsModelSaveReqVO updateReqVO) {
        modelService.updateModel(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除内容模型")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:model:delete')")
    public CommonResult<Boolean> deleteModel(@RequestParam("id") Long id) {
        modelService.deleteModel(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得内容模型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    public CommonResult<CmsModelRespVO> getModel(@RequestParam("id") Long id) {
        CmsModelDO model = modelService.getModel(id);
        return success(BeanUtils.toBean(model, CmsModelRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得内容模型分页")
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    public CommonResult<PageResult<CmsModelRespVO>> getModelPage(@Valid CmsModelPageReqVO pageReqVO) {
        PageResult<CmsModelDO> pageResult = modelService.getModelPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsModelRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出内容模型 Excel")
    @PreAuthorize("@ss.hasPermission('cms:model:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportModelExcel(@Valid CmsModelPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsModelDO> list = modelService.getModelPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "内容模型.xls", "数据", CmsModelRespVO.class,
                        BeanUtils.toBean(list, CmsModelRespVO.class));
    }

    // ==================== 子表（内容模型字段） ====================

    @GetMapping("/model-field/list-by-model-id")
    @Operation(summary = "获得内容模型字段列表")
    @Parameter(name = "modelId", description = "所属模型ID")
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    public CommonResult<List<CmsModelFieldDO>> getModelFieldListByModelId(@RequestParam("modelId") Long modelId) {
        return success(modelService.getModelFieldListByModelId(modelId));
    }

}