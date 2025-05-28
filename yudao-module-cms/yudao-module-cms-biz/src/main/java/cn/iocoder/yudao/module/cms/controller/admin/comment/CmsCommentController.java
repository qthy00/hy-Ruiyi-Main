package cn.iocoder.yudao.module.cms.controller.admin.comment;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.ip.core.utils.IPUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.property.impl.EnableCommentAudit;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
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
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentService;

@Tag(name = "管理后台 - CMS评论管理")
@RestController
@RequestMapping("/cms/comment")
@Validated
@RequiredArgsConstructor
public class CmsCommentController {


    private final CmsCommentService cmsCommentService;

    private final CmsSiteService siteService;


    @GetMapping("/config")
    @Operation(summary = "获取评论全局设置")
    @PreAuthorize("@ss.hasPermission('cms:comment:query')")
    public CommonResult<Boolean> getCommentConfig() {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);
        boolean value = EnableCommentAudit.getValue(site.getConfigProps());
        return success(value);
    }


    @PostMapping("/create")
    @Operation(summary = "创建评论")
    @PreAuthorize("@ss.hasPermission('cms:comment:create')")
    public CommonResult<Long> createComment(@Valid @RequestBody CommentSaveReqVO createReqVO) {
        return success(cmsCommentService.createComment(createReqVO));
    }

    @GetMapping("/page")
    @Operation(summary = "获得评论列表")
    @PreAuthorize("@ss.hasPermission('cms:comment:query')")
    public CommonResult<PageResult<CommentRespVO>> getCommentPage(@Valid CmsCommentPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<CmsCommentDO> pageResult = cmsCommentService.getCommentPage(pageReqVO);

        pageResult.getList().forEach(comment -> {
            comment.setArea(IPUtils.getArea(comment.getIp()).getName());
        });
        return success(BeanUtils.toBean(pageResult, CommentRespVO.class));
    }


    @GetMapping("/get")
    @Operation(summary = "获得评论")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:comment:query')")
    public CommonResult<CommentRespVO> getComment(@RequestParam("id") Long id) {
        CmsCommentDO comment = cmsCommentService.getComment(id);
        comment.setArea(IPUtils.getArea(comment.getIp()).getName());
        return success(BeanUtils.toBean(comment, CommentRespVO.class));
    }



    @PutMapping("/audit")
    @Operation(summary = "审核评论")
    @PreAuthorize("@ss.hasPermission('cms:comment:audit')")
    public CommonResult<Boolean> auditComment(@Valid @RequestBody AuditCommentReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUserId(userId);
        cmsCommentService.auditComment(reqVO);
        return success(true);
    }



    @DeleteMapping("/delete")
    @Operation(summary = "删除评论")
    @PreAuthorize("@ss.hasPermission('cms:comment:delete')")
    @Parameter(name = "ids", required = true, description = "编号数组", example = "1024,2048")
    public CommonResult<Boolean> deleteComment(@RequestParam("ids") List<Long> ids) {
        cmsCommentService.deleteComment(ids);
        return success(true);
    }
}