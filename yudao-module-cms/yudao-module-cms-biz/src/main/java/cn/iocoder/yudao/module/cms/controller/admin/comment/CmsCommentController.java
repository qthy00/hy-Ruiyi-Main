package cn.iocoder.yudao.module.cms.controller.admin.comment;

import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentLikeDO;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentLikeService;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentDO;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentService;

@Tag(name = "管理后台 - 评论")
@RestController
@RequestMapping("/cms/comment")
@Validated
public class CmsCommentController {

    @Resource
    private CmsCommentService cmsCommentService;

    @Resource
    private CmsCommentLikeService cmsCommentLikeService;


    @PostMapping("/create")
    @Operation(summary = "创建评论")
    @PreAuthorize("@ss.hasPermission('cms:comment:create')")
    public CommonResult<Long> createComment(@Valid @RequestBody CommentSaveReqVO createReqVO) {
        return success(cmsCommentService.createComment(createReqVO));
    }


    @GetMapping("/get")
    @Operation(summary = "获得评论")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:comment:query')")
    public CommonResult<CommentRespVO> getComment(@RequestParam("id") Long id) {
        CommentDO comment = cmsCommentService.getComment(id);
        return success(BeanUtils.toBean(comment, CommentRespVO.class));
    }


    @GetMapping("/page")
    @Operation(summary = "获得评论列表")
    @PreAuthorize("@ss.hasPermission('cms:comment:query')")
    public CommonResult<PageResult<CommentRespVO>> getCommentPage(@Valid CommentPageReqVO pageReqVO) {
        PageResult<CommentDO> pageResult = cmsCommentService.getCommentPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CommentRespVO.class));
    }


    @GetMapping("/reply/page")
    @Operation(summary = "评论回复列表")
    @PreAuthorize("@ss.hasPermission('cms:comment:query')")
    public CommonResult<PageResult<CommentRespVO>> getCommentReplyList(@Valid CommentPageReqVO reqVO) {
        PageResult<CommentDO> pageResult = cmsCommentService.getCommentReplyPage(reqVO);
        return success(BeanUtils.toBean(pageResult, CommentRespVO.class));
    }


    @GetMapping("/like/page")
    @Operation(summary = "点赞评论列表")
    @PreAuthorize("@ss.hasPermission('cms:comment:query')")
    public CommonResult<PageResult<CommentLikeRespVO>> getCommentLikeList(@Valid CommentPageReqVO reqVO) {
        PageResult<CommentLikeDO> pageResult = cmsCommentLikeService.getCommentLikePage(reqVO);
        return success(BeanUtils.toBean(pageResult, CommentLikeRespVO.class));
    }


    @PutMapping("/audit")
    @Operation(summary = "审核评论")
    @PreAuthorize("@ss.hasPermission('cms:comment:audit')")
    public CommonResult<Boolean> auditComment(@Valid AuditCommentReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUserId(userId);
        cmsCommentService.auditComment(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除评论")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:comment:delete')")
    public CommonResult<Boolean> deleteComment(@RequestParam("ids") List<Long> ids) {
        cmsCommentService.deleteComment(ids);
        return success(true);
    }
}