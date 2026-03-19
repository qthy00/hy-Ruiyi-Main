package cn.iocoder.yudao.module.member.controller.admin.searchHistory;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.member.controller.admin.searchHistory.vo.MemberSearchHistoryPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.searchHistory.vo.MemberSearchHistoryRespVO;
import cn.iocoder.yudao.module.member.controller.admin.searchHistory.vo.MemberSearchHistorySaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.searchHistory.MemberSearchHistoryDO;
import cn.iocoder.yudao.module.member.service.searchHistory.MemberSearchHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 用户搜索记录表")
@RestController
@RequestMapping("/member/search-history")
@Validated
public class MemberSearchHistoryController {

    @Resource
    private MemberSearchHistoryService searchHistoryService;

    @PostMapping("/create")
    @Operation(summary = "创建用户搜索记录表")
    @PreAuthorize("@ss.hasPermission('member:search-history:create')")
    public CommonResult<Long> createSearchHistory(@Valid @RequestBody MemberSearchHistorySaveReqVO createReqVO) {
        return success(searchHistoryService.createSearchHistory(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户搜索记录表")
    @PreAuthorize("@ss.hasPermission('member:search-history:update')")
    public CommonResult<Boolean> updateSearchHistory(@Valid @RequestBody MemberSearchHistorySaveReqVO updateReqVO) {
        searchHistoryService.updateSearchHistory(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户搜索记录表")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:search-history:delete')")
    public CommonResult<Boolean> deleteSearchHistory(@RequestParam("id") Long id) {
        searchHistoryService.deleteSearchHistory(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户搜索记录表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:search-history:query')")
    public CommonResult<MemberSearchHistoryRespVO> getSearchHistory(@RequestParam("id") Long id) {
        MemberSearchHistoryDO searchHistory = searchHistoryService.getSearchHistory(id);
        return success(BeanUtils.toBean(searchHistory, MemberSearchHistoryRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户搜索记录表分页")
    @PreAuthorize("@ss.hasPermission('member:search-history:query')")
    public CommonResult<PageResult<MemberSearchHistoryRespVO>> getSearchHistoryPage(@Valid MemberSearchHistoryPageReqVO pageReqVO) {
        PageResult<MemberSearchHistoryDO> pageResult = searchHistoryService.getSearchHistoryPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MemberSearchHistoryRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户搜索记录表 Excel")
    @PreAuthorize("@ss.hasPermission('member:search-history:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportSearchHistoryExcel(@Valid MemberSearchHistoryPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MemberSearchHistoryDO> list = searchHistoryService.getSearchHistoryPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户搜索记录表.xls", "数据", MemberSearchHistoryRespVO.class,
                        BeanUtils.toBean(list, MemberSearchHistoryRespVO.class));
    }

}