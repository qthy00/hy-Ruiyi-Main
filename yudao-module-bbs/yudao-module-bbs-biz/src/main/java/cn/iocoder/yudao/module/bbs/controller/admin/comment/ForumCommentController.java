package cn.iocoder.yudao.module.bbs.controller.admin.comment;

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
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;

import cn.iocoder.yudao.module.bbs.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.comment.ForumCommentDO;
import cn.iocoder.yudao.module.bbs.service.comment.ForumCommentService;
/**
 * @author Lilia
 * @Description
 * @date 2024-12-21 5:23
 **/
@Tag(name = "管理后台 - 论坛评论")
@RestController
@RequestMapping("/bbs/comment")
public class ForumCommentController {

    @Resource
    private ForumCommentService forumCommentService;

    @PostMapping("/create")
    @Operation(summary = "创建论坛评论")
    @PreAuthorize("@ss.hasPermission('bbs:forum-comment:create')")
    public CommonResult<Long> createForumComment(@Valid @RequestBody ForumCommentSaveReqVO createReqVO) {
        return success(forumCommentService.createForumComment(createReqVO, getClientIP()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新论坛评论")
    @PreAuthorize("@ss.hasPermission('bbs:forum-comment:update')")
    public CommonResult<Boolean> updateForumComment(@Valid @RequestBody ForumCommentSaveReqVO updateReqVO) {
        forumCommentService.updateForumComment(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除论坛评论")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('bbs:forum-comment:delete')")
    public CommonResult<Boolean> deleteForumComment(@RequestParam("id") Long id) {
        forumCommentService.deleteForumComment(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得论坛评论")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('bbs:forum-comment:query')")
    public CommonResult<ForumCommentRespVO> getForumComment(@RequestParam("id") Long id) {
        ForumCommentDO forumComment = forumCommentService.getForumComment(id);
        return success(BeanUtils.toBean(forumComment, ForumCommentRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得论坛评论分页")
    @PreAuthorize("@ss.hasPermission('bbs:forum-comment:query')")
    public CommonResult<PageResult<ForumCommentRespVO>> getForumCommentPage(@Valid ForumCommentPageReqVO pageReqVO) {
        PageResult<ForumCommentDO> pageResult = forumCommentService.getForumCommentPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ForumCommentRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出论坛评论 Excel")
    @PreAuthorize("@ss.hasPermission('bbs:forum-comment:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportForumCommentExcel(@Valid ForumCommentPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ForumCommentDO> list = forumCommentService.getForumCommentPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "论坛评论.xls", "数据", ForumCommentRespVO.class,
                        BeanUtils.toBean(list, ForumCommentRespVO.class));
    }

}