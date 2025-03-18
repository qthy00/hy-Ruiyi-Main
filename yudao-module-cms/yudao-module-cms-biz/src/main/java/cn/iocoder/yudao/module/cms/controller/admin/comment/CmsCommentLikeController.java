package cn.iocoder.yudao.module.cms.controller.admin.comment;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentLikeDO;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentLikeService;

@Tag(name = "管理后台 - CMS回复点赞")
@RestController
@RequestMapping("/cms/comment-like")
@Validated
public class CmsCommentLikeController {

    @Resource
    private CmsCommentLikeService cmsCommentLikeService;

    @PostMapping("/create")
    @Operation(summary = "创建CMS回复点赞")
    @PreAuthorize("@ss.hasPermission('cms:comment-like:create')")
    public CommonResult<Long> createCommentLike(@Valid @RequestBody CommentLikeSaveReqVO createReqVO) {
        return success(cmsCommentLikeService.createCommentLike(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新CMS回复点赞")
    @PreAuthorize("@ss.hasPermission('cms:comment-like:update')")
    public CommonResult<Boolean> updateCommentLike(@Valid @RequestBody CommentLikeSaveReqVO updateReqVO) {
        cmsCommentLikeService.updateCommentLike(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除CMS回复点赞")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:comment-like:delete')")
    public CommonResult<Boolean> deleteCommentLike(@RequestParam("id") Long id) {
        cmsCommentLikeService.deleteCommentLike(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得CMS回复点赞")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:comment-like:query')")
    public CommonResult<CommentLikeRespVO> getCommentLike(@RequestParam("id") Long id) {
        CommentLikeDO commentLike = cmsCommentLikeService.getCommentLike(id);
        return success(BeanUtils.toBean(commentLike, CommentLikeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得CMS回复点赞分页")
    @PreAuthorize("@ss.hasPermission('cms:comment-like:query')")
    public CommonResult<PageResult<CommentLikeRespVO>> getCommentLikePage(@Valid CommentLikePageReqVO pageReqVO) {
        PageResult<CommentLikeDO> pageResult = cmsCommentLikeService.getCommentLikePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CommentLikeRespVO.class));
    }


}