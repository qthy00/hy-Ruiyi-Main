package cn.iocoder.yudao.module.cms.controller.admin.modelrecord;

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

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.modelrecord.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.modelrecord.ModelRecordDO;
import cn.iocoder.yudao.module.cms.service.modelrecord.ModelRecordService;

@Tag(name = "管理后台 - 信息内容数据表记录")
@RestController
@RequestMapping("/cms/model-record")
@Validated
public class ModelRecordController {

    @Resource
    private ModelRecordService modelRecordService;

    @PostMapping("/create")
    @Operation(summary = "创建信息内容数据表记录")
    @PreAuthorize("@ss.hasPermission('cms:model-record:create')")
    public CommonResult<Integer> createModelRecord(@Valid @RequestBody ModelRecordSaveReqVO createReqVO) {
        return success(modelRecordService.createModelRecord(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新信息内容数据表记录")
    @PreAuthorize("@ss.hasPermission('cms:model-record:update')")
    public CommonResult<Boolean> updateModelRecord(@Valid @RequestBody ModelRecordSaveReqVO updateReqVO) {
        modelRecordService.updateModelRecord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除信息内容数据表记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:model-record:delete')")
    public CommonResult<Boolean> deleteModelRecord(@RequestParam("id") Integer id) {
        modelRecordService.deleteModelRecord(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得信息内容数据表记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:model-record:query')")
    public CommonResult<ModelRecordRespVO> getModelRecord(@RequestParam("id") Integer id) {
        ModelRecordDO modelRecord = modelRecordService.getModelRecord(id);
        return success(BeanUtils.toBean(modelRecord, ModelRecordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得信息内容数据表记录分页")
    @PreAuthorize("@ss.hasPermission('cms:model-record:query')")
    public CommonResult<PageResult<ModelRecordRespVO>> getModelRecordPage(@Valid ModelRecordPageReqVO pageReqVO) {
        PageResult<ModelRecordDO> pageResult = modelRecordService.getModelRecordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ModelRecordRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出信息内容数据表记录 Excel")
    @PreAuthorize("@ss.hasPermission('cms:model-record:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportModelRecordExcel(@Valid ModelRecordPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ModelRecordDO> list = modelRecordService.getModelRecordPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "信息内容数据表记录.xls", "数据", ModelRecordRespVO.class,
                        BeanUtils.toBean(list, ModelRecordRespVO.class));
    }

}