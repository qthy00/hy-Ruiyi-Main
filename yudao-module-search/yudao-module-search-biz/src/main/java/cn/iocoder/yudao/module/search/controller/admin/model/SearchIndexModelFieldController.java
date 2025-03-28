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
import cn.iocoder.yudao.module.search.dal.dataobject.model.SearchIndexModelFieldDO;
import cn.iocoder.yudao.module.search.service.model.SearchIndexModelFieldService;

@Tag(name = "管理后台 - 索引模型字段")
@RestController
@RequestMapping("/search/index-model-field")
@Validated
public class SearchIndexModelFieldController {

    @Resource
    private SearchIndexModelFieldService indexModelFieldService;

    @PostMapping("/create")
    @Operation(summary = "创建索引模型字段")
    @PreAuthorize("@ss.hasPermission('search:index-model-field:create')")
    public CommonResult<Long> createIndexModelField(@Valid @RequestBody SearchIndexModelFieldSaveReqVO createReqVO) {
        return success(indexModelFieldService.createIndexModelField(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新索引模型字段")
    @PreAuthorize("@ss.hasPermission('search:index-model-field:update')")
    public CommonResult<Boolean> updateIndexModelField(@Valid @RequestBody SearchIndexModelFieldSaveReqVO updateReqVO) {
        indexModelFieldService.updateIndexModelField(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除索引模型字段")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('search:index-model-field:delete')")
    public CommonResult<Boolean> deleteIndexModelField(@RequestParam("id") Long id) {
        indexModelFieldService.deleteIndexModelField(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得索引模型字段")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('search:index-model-field:query')")
    public CommonResult<SearchIndexModelFieldRespVO> getIndexModelField(@RequestParam("id") Long id) {
        SearchIndexModelFieldDO indexModelField = indexModelFieldService.getIndexModelField(id);
        return success(BeanUtils.toBean(indexModelField, SearchIndexModelFieldRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得索引模型字段分页")
    @PreAuthorize("@ss.hasPermission('search:index-model-field:query')")
    public CommonResult<PageResult<SearchIndexModelFieldRespVO>> getIndexModelFieldPage(@Valid SearchIndexModelFieldPageReqVO pageReqVO) {
        PageResult<SearchIndexModelFieldDO> pageResult = indexModelFieldService.getIndexModelFieldPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SearchIndexModelFieldRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出索引模型字段 Excel")
    @PreAuthorize("@ss.hasPermission('search:index-model-field:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportIndexModelFieldExcel(@Valid SearchIndexModelFieldPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SearchIndexModelFieldDO> list = indexModelFieldService.getIndexModelFieldPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "索引模型字段.xls", "数据", SearchIndexModelFieldRespVO.class,
                        BeanUtils.toBean(list, SearchIndexModelFieldRespVO.class));
    }

}