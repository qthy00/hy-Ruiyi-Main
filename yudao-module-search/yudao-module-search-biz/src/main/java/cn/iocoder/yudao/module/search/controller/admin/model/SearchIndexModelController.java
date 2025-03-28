package cn.iocoder.yudao.module.search.controller.admin.model;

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
    public CommonResult<Long> createIndexModel(@Valid @RequestBody SearchModelReqVO createReqVO) {
        return success(indexModelService.createIndexModel(createReqVO));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除索引模型")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('search:index-model:delete')")
    public CommonResult<Boolean> deleteIndexModel(@RequestParam("ids") List<Long> ids) {
        indexModelService.deleteIndexModel(ids);
        return success(true);
    }


    @GetMapping("/page")
    @Operation(summary = "获得索引模型分页")
    @PreAuthorize("@ss.hasPermission('search:index-model:query')")
    public CommonResult<PageResult<SearchIndexModelRespVO>> getIndexModelPage(@Valid SearchIndexModelPageReqVO pageReqVO) {
        PageResult<SearchIndexModelDO> pageResult = indexModelService.getIndexModelPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SearchIndexModelRespVO.class));
    }


}