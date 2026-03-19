package cn.iocoder.yudao.module.cms.controller.admin.comment;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.ip.core.utils.IPUtils;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.AuditCommentReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.CmsCommentPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.CommentReplyRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.CommentReplySaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentReplyDO;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentReplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 论坛回复")
@RestController
@RequestMapping("/cms/comment-reply")
@Validated
public class CmsCommentReplyController {

    @Resource
    private CmsCommentReplyService cmsCommentReplyService;


    @PostMapping("/create")
    @Operation(summary = "创建评论回复")
    @PreAuthorize("@ss.hasPermission('cms:comment:create')")
    public CommonResult<Long> createComment(@Valid @RequestBody CommentReplySaveReqVO createReqVO) {
        return success(cmsCommentReplyService.createCommentReply(createReqVO));
    }

    @GetMapping("/page")
    @Operation(summary = "获得论坛回复分页")
    @PreAuthorize("@ss.hasPermission('cms:comment:query')")
    public CommonResult<PageResult<CommentReplyRespVO>> getCommentReplyPage(@Valid CmsCommentPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<CmsCommentReplyDO> pageResult = cmsCommentReplyService.getCommentReplyPage(pageReqVO);
        pageResult.getList().forEach(comment -> {
            comment.setArea(IPUtils.getArea(comment.getIp()).getName());
        });
        return success(BeanUtils.toBean(pageResult, CommentReplyRespVO.class));
    }



    @GetMapping("/get")
    @Operation(summary = "获得论坛回复")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:comment:query')")
    public CommonResult<CommentReplyRespVO> getCommentReply(@RequestParam("id") Long id) {
        CmsCommentReplyDO commentReply = cmsCommentReplyService.getCommentReply(id);
        commentReply.setArea(IPUtils.getArea(commentReply.getIp()).getName());
        return success(BeanUtils.toBean(commentReply, CommentReplyRespVO.class));
    }


    @PutMapping("/audit")
    @Operation(summary = "审核评论")
    @PreAuthorize("@ss.hasPermission('cms:comment:audit')")
    public CommonResult<Boolean> auditComment(@Valid @RequestBody AuditCommentReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUserId(userId);
        cmsCommentReplyService.auditComment(reqVO);
        return success(true);
    }



    @DeleteMapping("/delete")
    @Operation(summary = "删除论坛回复")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:comment:delete')")
    public CommonResult<Boolean> deleteCommentReply(@RequestParam("ids") List<Long> ids) {
        cmsCommentReplyService.deleteCommentReply(ids);
        return success(true);
    }





}