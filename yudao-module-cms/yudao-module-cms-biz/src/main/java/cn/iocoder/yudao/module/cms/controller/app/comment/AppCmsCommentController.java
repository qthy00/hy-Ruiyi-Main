package cn.iocoder.yudao.module.cms.controller.app.comment;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.CommentSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.app.comment.vo.CommentVO;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 10:53
 **/
@Tag(name = "用户 APP - 评论")
@RestController
@RequestMapping("/cms/comment")
@Validated
public class AppCmsCommentController {

    @Resource
    private CmsCommentService cmsCommentService;

    @GetMapping("/{type}/{dataId}")
    @Operation(summary = "评论列表，按时间（ID）倒序")
    @Parameters({
            @Parameter(name = "type", description = "类型", required = true, example = "1"),
            @Parameter(name = "dataId", description = "数据ID", required = true, example = "1"),
            @Parameter(name = "limit", description = "每页条数", required = false, example = "10"),
            @Parameter(name = "offset", description = "偏移量", required = false, example = "0")
    })
    @PermitAll
    public CommonResult<List<CommentVO>> getCommentList(@PathVariable("type") String type,
                                                        @PathVariable("dataId") Long dataId,
                                                        @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
                                                        @RequestParam(value = "offset", defaultValue = "0") Long offset) {
        List<CommentVO> list = this.cmsCommentService.getCommentList(type, dataId, limit, offset);
        return success(list);
    }

    @GetMapping("/reply/{commentId}")
    @Operation(summary = "获取评论回复列表，按时间（ID）倒序")
    @Parameters({
            @Parameter(name = "commentId", description = "评论ID", required = true, example = "1"),
            @Parameter(name = "limit", description = "每页条数", required = false, example = "10"),
            @Parameter(name = "offset", description = "偏移量", required = false, example = "0")
    })
    @PermitAll
    public CommonResult<List<CommentVO>> getCommentReplyList(@PathVariable @Min(1) Long commentId,
                                                        @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
                                                        @RequestParam(value = "offset", defaultValue = "0") Long offset) {
        List<CommentVO> list = this.cmsCommentService.getCommentReplyList(commentId, limit, offset);
        return success(list);
    }


    @PostMapping("/submit")
    @Operation(summary = "提交评论")
    @PermitAll
    public CommonResult<Long> submitComment(@RequestBody CommentSaveReqVO reqVO) {
        Long userId = getLoginUserId();
        //reqVO.setUid(userId);
        Long comment = cmsCommentService.createComment(reqVO);
        return success(comment);
    }

    @PutMapping("/like/{commentId}")
    @Operation(summary = "点赞评论")
    @PermitAll
    public CommonResult<Boolean> likeComment(@PathVariable @Min(1) Long commentId) {
        Long userId = getLoginUserId();
        cmsCommentService.likeComment(commentId, userId);
        return success(true);
    }

    @DeleteMapping("/{commentId}")
    @Operation(summary = "删除评论")
    @PermitAll
    public CommonResult<Boolean> deleteMyComment(@PathVariable @Min(1) Long commentId) {
        Long userId = getLoginUserId();
        cmsCommentService.deleteUserComment(commentId, userId);
        return success(true);
    }

    @GetMapping("/user/{uid}")
    @Operation(summary = "获取用户评论列表")
    @Parameters({
            @Parameter(name = "uid", description = "用户ID", required = true, example = "1"),
            @Parameter(name = "type", description = "类型", required = true, example = "1"),
            @Parameter(name = "limit", description = "每页条数", required = false, example = "10"),
            @Parameter(name = "offset", description = "偏移量", required = false, example = "0")
    })
    @PermitAll
    public CommonResult<List<CommentVO>> getMemberCommentList(@PathVariable Long uid,
                                                              @RequestParam String type,
                                                              @RequestParam(required = false, defaultValue = "10") @Min(1) Integer limit,
                                                              @RequestParam(required = false, defaultValue = "0") @Min(0) Long offset) {
        List<CommentVO> list = this.cmsCommentService.getCommentListByMember(type, uid, limit, offset, false);
        return success(list);
    }

}
