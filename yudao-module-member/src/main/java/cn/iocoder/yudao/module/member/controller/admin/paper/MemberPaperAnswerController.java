package cn.iocoder.yudao.module.member.controller.admin.paper;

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

import cn.iocoder.yudao.module.member.controller.admin.paper.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.paper.MemberPaperAnswerDO;
import cn.iocoder.yudao.module.member.service.paper.MemberPaperAnswerService;

@Tag(name = "管理后台 - 用户试卷答题")
@RestController
@RequestMapping("/member/paper-answer")
@Validated
public class MemberPaperAnswerController {

    @Resource
    private MemberPaperAnswerService paperAnswerService;

    @PostMapping("/create")
    @Operation(summary = "创建用户试卷答题")
    @PreAuthorize("@ss.hasPermission('member:paper-answer:create')")
    public CommonResult<Long> createPaperAnswer(@Valid @RequestBody MemberPaperAnswerSaveReqVO createReqVO) {
        return success(paperAnswerService.createPaperAnswer(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户试卷答题")
    @PreAuthorize("@ss.hasPermission('member:paper-answer:update')")
    public CommonResult<Boolean> updatePaperAnswer(@Valid @RequestBody MemberPaperAnswerSaveReqVO updateReqVO) {
        paperAnswerService.updatePaperAnswer(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户试卷答题")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:paper-answer:delete')")
    public CommonResult<Boolean> deletePaperAnswer(@RequestParam("id") Long id) {
        paperAnswerService.deletePaperAnswer(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除用户试卷答题")
                @PreAuthorize("@ss.hasPermission('member:paper-answer:delete')")
    public CommonResult<Boolean> deletePaperAnswerList(@RequestParam("ids") List<Long> ids) {
        paperAnswerService.deletePaperAnswerListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户试卷答题")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:paper-answer:query')")
    public CommonResult<MemberPaperAnswerRespVO> getPaperAnswer(@RequestParam("id") Long id) {
        MemberPaperAnswerDO paperAnswer = paperAnswerService.getPaperAnswer(id);
        return success(BeanUtils.toBean(paperAnswer, MemberPaperAnswerRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户试卷答题分页")
    @PreAuthorize("@ss.hasPermission('member:paper-answer:query')")
    public CommonResult<PageResult<MemberPaperAnswerRespVO>> getPaperAnswerPage(@Valid MemberPaperAnswerPageReqVO pageReqVO) {
        PageResult<MemberPaperAnswerDO> pageResult = paperAnswerService.getPaperAnswerPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MemberPaperAnswerRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户试卷答题 Excel")
    @PreAuthorize("@ss.hasPermission('member:paper-answer:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportPaperAnswerExcel(@Valid MemberPaperAnswerPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MemberPaperAnswerDO> list = paperAnswerService.getPaperAnswerPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户试卷答题.xls", "数据", MemberPaperAnswerRespVO.class,
                        BeanUtils.toBean(list, MemberPaperAnswerRespVO.class));
    }

}