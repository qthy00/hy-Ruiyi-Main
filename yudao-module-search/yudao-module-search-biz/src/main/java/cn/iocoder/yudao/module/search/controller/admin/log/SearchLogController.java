package cn.iocoder.yudao.module.search.controller.admin.log;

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

import cn.iocoder.yudao.module.search.controller.admin.log.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.log.SearchLogDO;
import cn.iocoder.yudao.module.search.service.log.SearchLogService;

@Tag(name = "管理后台 - 搜索日志")
@RestController
@RequestMapping("/search/log")
@Validated
public class SearchLogController {

    @Resource
    private SearchLogService logService;

    @DeleteMapping("/delete")
    @Operation(summary = "删除搜索日志")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('search:log:delete')")
    public CommonResult<Boolean> deleteLog(@RequestParam("ids") List<Long> ids) {
        logService.deleteLog(ids);
        return success(true);
    }


    @GetMapping("/page")
    @Operation(summary = "获得搜索日志分页")
    @PreAuthorize("@ss.hasPermission('search:log:query')")
    public CommonResult<PageResult<SearchLogRespVO>> getLogPage(@Valid SearchLogPageReqVO pageReqVO) {
        PageResult<SearchLogDO> pageResult = logService.getLogPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SearchLogRespVO.class));
    }


}