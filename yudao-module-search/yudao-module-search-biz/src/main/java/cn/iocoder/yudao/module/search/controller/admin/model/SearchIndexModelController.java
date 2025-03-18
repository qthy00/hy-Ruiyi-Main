package cn.iocoder.yudao.module.search.controller.admin.model;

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

import cn.iocoder.yudao.module.search.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.model.SearchIndexModelDO;
import cn.iocoder.yudao.module.search.service.model.SearchIndexModelService;

@Tag(name = "管理后台 - 索引模型")
@RestController
@RequestMapping("/search/index-model")
@Validated
public class SearchIndexModelController {

    @Resource
    private SearchIndexModelService indexModelService;

    @PostMapping("/create")
    @Operation(summary = "创建索引模型")
    @PreAuthorize("@ss.hasPermission('search:index-model:create')")
    public CommonResult<Long> createIndexModel(@Valid @RequestBody SearchIndexModelSaveReqVO createReqVO) {
        return success(indexModelService.createIndexModel(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新索引模型")
    @PreAuthorize("@ss.hasPermission('search:index-model:update')")
    public CommonResult<Boolean> updateIndexModel(@Valid @RequestBody SearchIndexModelSaveReqVO updateReqVO) {
        indexModelService.updateIndexModel(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除索引模型")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('search:index-model:delete')")
    public CommonResult<Boolean> deleteIndexModel(@RequestParam("id") Long id) {
        indexModelService.deleteIndexModel(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得索引模型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('search:index-model:query')")
    public CommonResult<SearchIndexModelRespVO> getIndexModel(@RequestParam("id") Long id) {
        SearchIndexModelDO indexModel = indexModelService.getIndexModel(id);
        return success(BeanUtils.toBean(indexModel, SearchIndexModelRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得索引模型分页")
    @PreAuthorize("@ss.hasPermission('search:index-model:query')")
    public CommonResult<PageResult<SearchIndexModelRespVO>> getIndexModelPage(@Valid SearchIndexModelPageReqVO pageReqVO) {
        PageResult<SearchIndexModelDO> pageResult = indexModelService.getIndexModelPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SearchIndexModelRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出索引模型 Excel")
    @PreAuthorize("@ss.hasPermission('search:index-model:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportIndexModelExcel(@Valid SearchIndexModelPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SearchIndexModelDO> list = indexModelService.getIndexModelPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "索引模型.xls", "数据", SearchIndexModelRespVO.class,
                        BeanUtils.toBean(list, SearchIndexModelRespVO.class));
    }

}