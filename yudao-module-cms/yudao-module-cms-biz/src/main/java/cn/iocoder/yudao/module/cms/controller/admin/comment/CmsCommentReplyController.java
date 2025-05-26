package cn.iocoder.yudao.module.cms.controller.admin.comment;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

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

import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentReplyDO;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentReplyService;

@Tag(name = "管理后台 - 论坛回复")
@RestController
@RequestMapping("/cms/comment-reply")
@Validated
public class CmsCommentReplyController {

    @Resource
    private CmsCommentReplyService cmsCommentReplyService;

    @PostMapping("/create")
    @Operation(summary = "创建论坛回复")
    @PreAuthorize("@ss.hasPermission('cms:comment-reply:create')")
    public CommonResult<Long> createCommentReply(@Valid @RequestBody CommentReplySaveReqVO createReqVO) {
        return success(cmsCommentReplyService.createCommentReply(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新论坛回复")
    @PreAuthorize("@ss.hasPermission('cms:comment-reply:update')")
    public CommonResult<Boolean> updateCommentReply(@Valid @RequestBody CommentReplySaveReqVO updateReqVO) {
        cmsCommentReplyService.updateCommentReply(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除论坛回复")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:comment-reply:delete')")
    public CommonResult<Boolean> deleteCommentReply(@RequestParam("id") Long id) {
        cmsCommentReplyService.deleteCommentReply(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得论坛回复")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:comment-reply:query')")
    public CommonResult<CommentReplyRespVO> getCommentReply(@RequestParam("id") Long id) {
        CmsCommentReplyDO commentReply = cmsCommentReplyService.getCommentReply(id);
        return success(BeanUtils.toBean(commentReply, CommentReplyRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得论坛回复分页")
    @PreAuthorize("@ss.hasPermission('cms:comment-reply:query')")
    public CommonResult<PageResult<CommentReplyRespVO>> getCommentReplyPage(@Valid CommentReplyPageReqVO pageReqVO) {
        PageResult<CmsCommentReplyDO> pageResult = cmsCommentReplyService.getCommentReplyPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CommentReplyRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出论坛回复 Excel")
    @PreAuthorize("@ss.hasPermission('cms:comment-reply:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCommentReplyExcel(@Valid CommentReplyPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsCommentReplyDO> list = cmsCommentReplyService.getCommentReplyPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "论坛回复.xls", "数据", CommentReplyRespVO.class,
                        BeanUtils.toBean(list, CommentReplyRespVO.class));
    }

}