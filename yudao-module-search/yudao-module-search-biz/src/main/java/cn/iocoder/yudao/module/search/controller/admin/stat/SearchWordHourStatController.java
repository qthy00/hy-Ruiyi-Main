package cn.iocoder.yudao.module.search.controller.admin.stat;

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

import cn.iocoder.yudao.module.search.controller.admin.stat.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.stat.SearchWordHourStatDO;
import cn.iocoder.yudao.module.search.service.stat.SearchWordHourStatService;

@Tag(name = "管理后台 - 搜索词小时统计数据")
@RestController
@RequestMapping("/search/word-hour-stat")
@Validated
public class SearchWordHourStatController {

    @Resource
    private SearchWordHourStatService wordHourStatService;

    @PostMapping("/create")
    @Operation(summary = "创建搜索词小时统计数据")
    @PreAuthorize("@ss.hasPermission('search:word-hour-stat:create')")
    public CommonResult<Long> createWordHourStat(@Valid @RequestBody SearchWordHourStatSaveReqVO createReqVO) {
        return success(wordHourStatService.createWordHourStat(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新搜索词小时统计数据")
    @PreAuthorize("@ss.hasPermission('search:word-hour-stat:update')")
    public CommonResult<Boolean> updateWordHourStat(@Valid @RequestBody SearchWordHourStatSaveReqVO updateReqVO) {
        wordHourStatService.updateWordHourStat(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除搜索词小时统计数据")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('search:word-hour-stat:delete')")
    public CommonResult<Boolean> deleteWordHourStat(@RequestParam("id") Long id) {
        wordHourStatService.deleteWordHourStat(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得搜索词小时统计数据")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('search:word-hour-stat:query')")
    public CommonResult<SearchWordHourStatRespVO> getWordHourStat(@RequestParam("id") Long id) {
        SearchWordHourStatDO wordHourStat = wordHourStatService.getWordHourStat(id);
        return success(BeanUtils.toBean(wordHourStat, SearchWordHourStatRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得搜索词小时统计数据分页")
    @PreAuthorize("@ss.hasPermission('search:word-hour-stat:query')")
    public CommonResult<PageResult<SearchWordHourStatRespVO>> getWordHourStatPage(@Valid SearchWordHourStatPageReqVO pageReqVO) {
        PageResult<SearchWordHourStatDO> pageResult = wordHourStatService.getWordHourStatPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SearchWordHourStatRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出搜索词小时统计数据 Excel")
    @PreAuthorize("@ss.hasPermission('search:word-hour-stat:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportWordHourStatExcel(@Valid SearchWordHourStatPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SearchWordHourStatDO> list = wordHourStatService.getWordHourStatPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "搜索词小时统计数据.xls", "数据", SearchWordHourStatRespVO.class,
                        BeanUtils.toBean(list, SearchWordHourStatRespVO.class));
    }

}