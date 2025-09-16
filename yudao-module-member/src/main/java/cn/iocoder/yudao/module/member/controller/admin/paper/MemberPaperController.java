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
import cn.iocoder.yudao.module.member.dal.dataobject.paper.MemberPaperDO;
import cn.iocoder.yudao.module.member.service.paper.MemberPaperService;

@Tag(name = "管理后台 - 存储用户的交卷情况")
@RestController
@RequestMapping("/member/paper")
@Validated
public class MemberPaperController {

    @Resource
    private MemberPaperService paperService;

    @PostMapping("/create")
    @Operation(summary = "创建存储用户的交卷情况")
    @PreAuthorize("@ss.hasPermission('member:paper:create')")
    public CommonResult<Long> createPaper(@Valid @RequestBody MemberPaperSaveReqVO createReqVO) {
        return success(paperService.createPaper(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新存储用户的交卷情况")
    @PreAuthorize("@ss.hasPermission('member:paper:update')")
    public CommonResult<Boolean> updatePaper(@Valid @RequestBody MemberPaperSaveReqVO updateReqVO) {
        paperService.updatePaper(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除存储用户的交卷情况")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:paper:delete')")
    public CommonResult<Boolean> deletePaper(@RequestParam("id") Long id) {
        paperService.deletePaper(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除存储用户的交卷情况")
                @PreAuthorize("@ss.hasPermission('member:paper:delete')")
    public CommonResult<Boolean> deletePaperList(@RequestParam("ids") List<Long> ids) {
        paperService.deletePaperListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得存储用户的交卷情况")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:paper:query')")
    public CommonResult<MemberPaperRespVO> getPaper(@RequestParam("id") Long id) {
        MemberPaperDO paper = paperService.getPaper(id);
        return success(BeanUtils.toBean(paper, MemberPaperRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得存储用户的交卷情况分页")
    @PreAuthorize("@ss.hasPermission('member:paper:query')")
    public CommonResult<PageResult<MemberPaperRespVO>> getPaperPage(@Valid MemberPaperPageReqVO pageReqVO) {
        PageResult<MemberPaperDO> pageResult = paperService.getPaperPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MemberPaperRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出存储用户的交卷情况 Excel")
    @PreAuthorize("@ss.hasPermission('member:paper:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportPaperExcel(@Valid MemberPaperPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MemberPaperDO> list = paperService.getPaperPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "存储用户的交卷情况.xls", "数据", MemberPaperRespVO.class,
                        BeanUtils.toBean(list, MemberPaperRespVO.class));
    }

}