package cn.iocoder.yudao.module.search.controller.admin.dict;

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

import cn.iocoder.yudao.module.search.controller.admin.dict.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.dict.SearchDictWordDO;
import cn.iocoder.yudao.module.search.service.dict.SearchDictWordService;

@Tag(name = "管理后台 - 自定义词词库")
@RestController
@RequestMapping("/search/dict-word")
@Validated
public class SearchDictWordController {

    @Resource
    private SearchDictWordService dictWordService;

    @PostMapping("/create")
    @Operation(summary = "创建自定义词词库")
    @PreAuthorize("@ss.hasPermission('search:dict-word:create')")
    public CommonResult<Long> createDictWord(@Valid @RequestBody SearchDictWordSaveReqVO createReqVO) {
        return success(dictWordService.createDictWord(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新自定义词词库")
    @PreAuthorize("@ss.hasPermission('search:dict-word:update')")
    public CommonResult<Boolean> updateDictWord(@Valid @RequestBody SearchDictWordSaveReqVO updateReqVO) {
        dictWordService.updateDictWord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除自定义词词库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('search:dict-word:delete')")
    public CommonResult<Boolean> deleteDictWord(@RequestParam("id") Long id) {
        dictWordService.deleteDictWord(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得自定义词词库")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('search:dict-word:query')")
    public CommonResult<SearchDictWordRespVO> getDictWord(@RequestParam("id") Long id) {
        SearchDictWordDO dictWord = dictWordService.getDictWord(id);
        return success(BeanUtils.toBean(dictWord, SearchDictWordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得自定义词词库分页")
    @PreAuthorize("@ss.hasPermission('search:dict-word:query')")
    public CommonResult<PageResult<SearchDictWordRespVO>> getDictWordPage(@Valid SearchDictWordPageReqVO pageReqVO) {
        PageResult<SearchDictWordDO> pageResult = dictWordService.getDictWordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SearchDictWordRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出自定义词词库 Excel")
    @PreAuthorize("@ss.hasPermission('search:dict-word:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDictWordExcel(@Valid SearchDictWordPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SearchDictWordDO> list = dictWordService.getDictWordPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "自定义词词库.xls", "数据", SearchDictWordRespVO.class,
                        BeanUtils.toBean(list, SearchDictWordRespVO.class));
    }

}