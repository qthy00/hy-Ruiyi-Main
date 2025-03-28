package cn.iocoder.yudao.module.search.controller.admin.word;

import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.search.dal.dataobject.stat.SearchWordHourStatDO;
import cn.iocoder.yudao.module.search.service.stat.SearchWordHourStatService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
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

import java.time.LocalDateTime;
import java.util.*;
import java.io.IOException;
import java.util.stream.Collectors;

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
@RequiredArgsConstructor
public class SearchWordController {


    private final SearchWordService wordService;

    private final SearchWordHourStatService searchWordHourStatService;



    @PostMapping("/create")
    @Operation(summary = "新增搜索词")
    @PreAuthorize("@ss.hasPermission('search:word:create')")
    public CommonResult<Long> createWord(@Valid @RequestBody SearchWordSaveReqVO createReqVO) {
        return success(wordService.createWord(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "编辑搜索词")
    @PreAuthorize("@ss.hasPermission('search:word:update')")
    public CommonResult<Boolean> updateWord(@Valid @RequestBody SearchWordSaveReqVO updateReqVO) {
        wordService.updateWord(updateReqVO);
        return success(true);
    }


    @PutMapping("/set_top")
    @Operation(summary = "设置搜索词置顶")
    @PreAuthorize("@ss.hasPermission('search:word:update')")
    public CommonResult<Boolean> setTop(@Valid @RequestBody SearchWordToppingReqVO reqVO) {
        wordService.setTop(reqVO);
        return success(true);
    }

    @PutMapping("/cancel_top")
    @Operation(summary = "设置搜索词取消置顶")
    @PreAuthorize("@ss.hasPermission('search:word:update')")
    public CommonResult<Boolean> cancelTop(@Valid @RequestBody SearchWordToppingReqVO reqVO) {
        wordService.cancelTop(reqVO);
        return success(true);
    }


    @DeleteMapping("/delete")
    @Operation(summary = "删除搜索词统计")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('search:word:delete')")
    public CommonResult<Boolean> deleteWord(@RequestParam("ids") List<Long> ids) {
        wordService.deleteWord(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得搜索词统计")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('search:word:query')")
    public CommonResult<SearchWordRespVO> getWord(@RequestParam("id") Long id) {
        SearchWordDO word = wordService.getSearchWord(id);
        return success(BeanUtils.toBean(word, SearchWordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得搜索词统计分页")
    @PreAuthorize("@ss.hasPermission('search:word:query')")
    public CommonResult<PageResult<SearchWordRespVO>> getWordPage(@Valid SearchWordPageReqVO pageReqVO) {
        PageResult<SearchWordDO> pageResult = wordService.getWordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SearchWordRespVO.class));
    }

    @GetMapping("/trend")
    @Operation(summary = "统计搜索趋势")
    public CommonResult<?> getTrendStatData(@RequestParam @Min(1) Long wordId,
                                            @RequestParam LocalDateTime beginTime,
                                            @RequestParam LocalDateTime endTime) {

        LambdaQueryWrapper<SearchWordHourStatDO> wrapper = new LambdaQueryWrapperX<SearchWordHourStatDO>()
                .eqIfPresent(SearchWordHourStatDO::getWordId, wordId)
                .geIfPresent(SearchWordHourStatDO::getHour, DateUtils.FORMAT_YYYYMMDDHH.format(beginTime))
                .leIfPresent(SearchWordHourStatDO::getHour, DateUtils.FORMAT_YYYYMMDDHH.format(endTime))
                .orderByAsc(SearchWordHourStatDO::getHour);

        List<SearchWordHourStatDO> list = this.searchWordHourStatService.getListByQuery(wrapper);

        Map<String, SearchWordHourStatDO> collect = list.stream()
                .collect(Collectors.toMap(SearchWordHourStatDO::getHour, s -> s));


        List<String> xAxisData = new ArrayList<>();
        Map<String, List<Long>> lineData = new HashMap<>();
        List<Long> searchCountData = new ArrayList<>();

        while (!beginTime.isAfter(endTime)) {
            String hourStr = DateUtils.FORMAT_YYYYMMDDHH.format(beginTime);
            xAxisData.add(hourStr);

            SearchWordHourStatDO stat = collect.get(hourStr);
            searchCountData.add(Objects.isNull(stat) ? 0 : stat.getSearchCount());

            beginTime = beginTime.plusHours(1);
        }
        lineData.put("SearchCount", searchCountData);
        return success(Map.of("xAxisData", xAxisData, "lineData", lineData));
    }

}