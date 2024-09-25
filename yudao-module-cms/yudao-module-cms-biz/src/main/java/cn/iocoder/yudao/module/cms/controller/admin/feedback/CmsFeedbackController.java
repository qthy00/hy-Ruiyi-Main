package cn.iocoder.yudao.module.cms.controller.admin.feedback;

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

import cn.iocoder.yudao.module.cms.controller.admin.feedback.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.feedback.CmsFeedbackDO;
import cn.iocoder.yudao.module.cms.service.feedback.CmsFeedbackService;

/**
 * @author qthy-Lilia
 */
@Tag(name = "管理后台 - 用户反馈")
@RestController
@RequestMapping("/cms/feedback")
@Validated
public class CmsFeedbackController {

    @Resource
    private CmsFeedbackService feedbackService;

    @PostMapping("/create")
    @Operation(summary = "创建用户反馈")
    //@PreAuthorize("@ss.hasPermission('cms:feedback:create')")
    public CommonResult<Long> createFeedback(@Valid @RequestBody CmsFeedbackSaveReqVO createReqVO) {
        return success(feedbackService.createFeedback(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户反馈")
    //@PreAuthorize("@ss.hasPermission('cms:feedback:update')")
    public CommonResult<Boolean> updateFeedback(@Valid @RequestBody CmsFeedbackSaveReqVO updateReqVO) {
        feedbackService.updateFeedback(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户反馈")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('cms:feedback:delete')")
    public CommonResult<Boolean> deleteFeedback(@RequestParam("id") Long id) {
        feedbackService.deleteFeedback(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户反馈")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('cms:feedback:query')")
    public CommonResult<CmsFeedbackRespVO> getFeedback(@RequestParam("id") Long id) {
        CmsFeedbackDO feedback = feedbackService.getFeedback(id);
        return success(BeanUtils.toBean(feedback, CmsFeedbackRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户反馈分页")
    //@PreAuthorize("@ss.hasPermission('cms:feedback:query')")
    public CommonResult<PageResult<CmsFeedbackRespVO>> getFeedbackPage(@Valid CmsFeedbackPageReqVO pageReqVO) {
        PageResult<CmsFeedbackDO> pageResult = feedbackService.getFeedbackPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsFeedbackRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户反馈 Excel")
    //@PreAuthorize("@ss.hasPermission('cms:feedback:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportFeedbackExcel(@Valid CmsFeedbackPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsFeedbackDO> list = feedbackService.getFeedbackPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户反馈.xls", "数据", CmsFeedbackRespVO.class,
                        BeanUtils.toBean(list, CmsFeedbackRespVO.class));
    }

}