package cn.iocoder.yudao.module.statistic.controller.admin.record;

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

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.statistic.controller.admin.record.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.record.CmsAnswerRecordsDO;
import cn.iocoder.yudao.module.statistic.service.record.CmsAnswerRecordsService;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-13 22:32
 **/
@Tag(name = "管理后台 - 用户答题记录")
@RestController
@RequestMapping("/statistic/answer-records")
@Validated
public class CmsAnswerRecordsController {

    @Resource
    private CmsAnswerRecordsService cmsAnswerRecordsService;

    @PostMapping("/create")
    @Operation(summary = "创建用户答题记录")
    @PreAuthorize("@ss.hasPermission('statistic:cms-answer-records:create')")
    public CommonResult<Long> createCmsAnswerRecords(@Valid @RequestBody CmsAnswerRecordsSaveReqVO createReqVO) {
        return success(cmsAnswerRecordsService.createCmsAnswerRecords(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户答题记录")
    @PreAuthorize("@ss.hasPermission('statistic:cms-answer-records:update')")
    public CommonResult<Boolean> updateCmsAnswerRecords(@Valid @RequestBody CmsAnswerRecordsSaveReqVO updateReqVO) {
        cmsAnswerRecordsService.updateCmsAnswerRecords(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户答题记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('statistic:cms-answer-records:delete')")
    public CommonResult<Boolean> deleteCmsAnswerRecords(@RequestParam("id") Long id) {
        cmsAnswerRecordsService.deleteCmsAnswerRecords(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户答题记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('statistic:cms-answer-records:query')")
    public CommonResult<CmsAnswerRecordsRespVO> getCmsAnswerRecords(@RequestParam("id") Long id) {
        CmsAnswerRecordsDO cmsAnswerRecords = cmsAnswerRecordsService.getCmsAnswerRecords(id);
        return success(BeanUtils.toBean(cmsAnswerRecords, CmsAnswerRecordsRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户答题记录分页")
    @PreAuthorize("@ss.hasPermission('statistic:cms-answer-records:query')")
    public CommonResult<PageResult<CmsAnswerRecordsRespVO>> getCmsAnswerRecordsPage(@Valid CmsAnswerRecordsPageReqVO pageReqVO) {
        PageResult<CmsAnswerRecordsDO> pageResult = cmsAnswerRecordsService.getCmsAnswerRecordsPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsAnswerRecordsRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户答题记录 Excel")
    @PreAuthorize("@ss.hasPermission('statistic:cms-answer-records:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCmsAnswerRecordsExcel(@Valid CmsAnswerRecordsPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsAnswerRecordsDO> list = cmsAnswerRecordsService.getCmsAnswerRecordsPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户答题记录.xls", "数据", CmsAnswerRecordsRespVO.class,
                        BeanUtils.toBean(list, CmsAnswerRecordsRespVO.class));
    }

}