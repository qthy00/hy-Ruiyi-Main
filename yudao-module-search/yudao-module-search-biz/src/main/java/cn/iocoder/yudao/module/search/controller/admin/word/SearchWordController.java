package cn.iocoder.yudao.module.search.controller.admin.word;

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

import cn.iocoder.yudao.module.search.controller.admin.word.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.word.SearchWordDO;
import cn.iocoder.yudao.module.search.service.word.SearchWordService;

@Tag(name = "管理后台 - 搜索词统计")
@RestController
@RequestMapping("/search/word")
@Validated
public class SearchWordController {

    @Resource
    private SearchWordService wordService;

    @PostMapping("/create")
    @Operation(summary = "创建搜索词统计")
    @PreAuthorize("@ss.hasPermission('search:word:create')")
    public CommonResult<Long> createWord(@Valid @RequestBody SearchWordSaveReqVO createReqVO) {
        return success(wordService.createWord(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新搜索词统计")
    @PreAuthorize("@ss.hasPermission('search:word:update')")
    public CommonResult<Boolean> updateWord(@Valid @RequestBody SearchWordSaveReqVO updateReqVO) {
        wordService.updateWord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除搜索词统计")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('search:word:delete')")
    public CommonResult<Boolean> deleteWord(@RequestParam("id") Long id) {
        wordService.deleteWord(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得搜索词统计")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('search:word:query')")
    public CommonResult<SearchWordRespVO> getWord(@RequestParam("id") Long id) {
        SearchWordDO word = wordService.getWord(id);
        return success(BeanUtils.toBean(word, SearchWordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得搜索词统计分页")
    @PreAuthorize("@ss.hasPermission('search:word:query')")
    public CommonResult<PageResult<SearchWordRespVO>> getWordPage(@Valid SearchWordPageReqVO pageReqVO) {
        PageResult<SearchWordDO> pageResult = wordService.getWordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SearchWordRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出搜索词统计 Excel")
    @PreAuthorize("@ss.hasPermission('search:word:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportWordExcel(@Valid SearchWordPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SearchWordDO> list = wordService.getWordPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "搜索词统计.xls", "数据", SearchWordRespVO.class,
                        BeanUtils.toBean(list, SearchWordRespVO.class));
    }

}