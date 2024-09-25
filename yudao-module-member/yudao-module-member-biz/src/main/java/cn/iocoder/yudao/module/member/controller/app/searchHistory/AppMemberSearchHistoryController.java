package cn.iocoder.yudao.module.member.controller.app.searchHistory;

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.framework.security.core.annotations.PreAuthenticated;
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

@Tag(name = "管理后台 - 用户搜索记录")
@RestController
@RequestMapping("/member/search-history")
@Validated
public class AppMemberSearchHistoryController {

    @Resource
    private MemberSearchHistoryService searchHistoryService;

    @PostMapping("/create")
    @Operation(summary = "创建用户搜索记录")
    @PreAuthenticated
    public CommonResult<Long> createSearchHistory(@Valid @RequestBody MemberSearchHistorySaveReqVO createReqVO) {
        return success(searchHistoryService.createSearchHistory(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户搜索记录")
    @PreAuthenticated
    public CommonResult<Boolean> updateSearchHistory(@Valid @RequestBody MemberSearchHistorySaveReqVO updateReqVO) {
        searchHistoryService.updateSearchHistory(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户搜索记录表")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthenticated
    public CommonResult<Boolean> deleteSearchHistory(@RequestParam("id") Long id) {
        searchHistoryService.deleteSearchHistory(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户搜索记录表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthenticated
    public CommonResult<MemberSearchHistoryRespVO> getSearchHistory(@RequestParam("id") Long id) {
        MemberSearchHistoryDO searchHistory = searchHistoryService.getSearchHistory(id);
        return success(BeanUtils.toBean(searchHistory, MemberSearchHistoryRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得用户搜索记录列表")
    @PreAuthenticated
    public CommonResult<List<MemberSearchHistoryRespVO>> getSearchHistoryPage() {
        List<MemberSearchHistoryDO> list = searchHistoryService.getSearchHistoryList();
        return success(BeanUtils.toBean(list, MemberSearchHistoryRespVO.class));
    }
}