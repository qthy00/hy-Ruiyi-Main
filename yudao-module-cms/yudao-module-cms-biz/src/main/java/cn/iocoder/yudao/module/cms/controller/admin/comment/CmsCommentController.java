package cn.iocoder.yudao.module.cms.controller.admin.comment;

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

import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentService;

@Tag(name = "管理后台 - 用户评论")
@RestController
@RequestMapping("/cms/comment")
@Validated
public class CmsCommentController {

    @Resource
    private CmsCommentService commentService;

    @PostMapping("/create")
    @Operation(summary = "创建用户评论")
    @PreAuthorize("@ss.hasPermission('cms:comment:create')")
    public CommonResult<Long> createComment(@Valid @RequestBody CmsCommentSaveReqVO createReqVO) {
        return success(commentService.createComment(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户评论")
    @PreAuthorize("@ss.hasPermission('cms:comment:update')")
    public CommonResult<Boolean> updateComment(@Valid @RequestBody CmsCommentSaveReqVO updateReqVO) {
        commentService.updateComment(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户评论")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:comment:delete')")
    public CommonResult<Boolean> deleteComment(@RequestParam("id") Long id) {
        commentService.deleteComment(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户评论")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:comment:query')")
    public CommonResult<CmsCommentRespVO> getComment(@RequestParam("id") Long id) {
        CmsCommentDO comment = commentService.getComment(id);
        return success(BeanUtils.toBean(comment, CmsCommentRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户评论分页")
    @PreAuthorize("@ss.hasPermission('cms:comment:query')")
    public CommonResult<PageResult<CmsCommentRespVO>> getCommentPage(@Valid CmsCommentPageReqVO pageReqVO) {
        PageResult<CmsCommentDO> pageResult = commentService.getCommentPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsCommentRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户评论 Excel")
    @PreAuthorize("@ss.hasPermission('cms:comment:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCommentExcel(@Valid CmsCommentPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsCommentDO> list = commentService.getCommentPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户评论.xls", "数据", CmsCommentRespVO.class,
                        BeanUtils.toBean(list, CmsCommentRespVO.class));
    }

}