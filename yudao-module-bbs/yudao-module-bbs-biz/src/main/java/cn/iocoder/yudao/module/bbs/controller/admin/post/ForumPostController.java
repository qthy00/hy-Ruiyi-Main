package cn.iocoder.yudao.module.bbs.controller.admin.post;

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

import cn.iocoder.yudao.module.bbs.controller.admin.post.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.post.ForumPostDO;
import cn.iocoder.yudao.module.bbs.service.post.ForumPostService;
/**
 * @author Lilia
 * @Description
 * @date 2024-12-09 1:41
 **/
@Tag(name = "管理后台 - 论坛帖子")
@RestController
@RequestMapping("/bbs/post")
@Validated
public class ForumPostController {

    @Resource
    private ForumPostService forumPostService;

    @PostMapping("/create")
    @Operation(summary = "创建论坛帖子")
    @PreAuthorize("@ss.hasPermission('bbs:forum-post:create')")
    public CommonResult<Long> createForumPost(@Valid @RequestBody ForumPostSaveReqVO createReqVO) {
        return success(forumPostService.createForumPost(createReqVO, getClientIP()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新论坛帖子")
    @PreAuthorize("@ss.hasPermission('bbs:forum-post:update')")
    public CommonResult<Boolean> updateForumPost(@Valid @RequestBody ForumPostSaveReqVO updateReqVO) {
        forumPostService.updateForumPost(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除论坛帖子")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('bbs:forum-post:delete')")
    public CommonResult<Boolean> deleteForumPost(@RequestParam("id") Long id) {
        forumPostService.deleteForumPost(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得论坛帖子")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('bbs:forum-post:query')")
    public CommonResult<ForumPostRespVO> getForumPost(@RequestParam("id") Long id) {
        ForumPostDO forumPost = forumPostService.getForumPost(id);
        return success(BeanUtils.toBean(forumPost, ForumPostRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得论坛帖子分页")
    @PreAuthorize("@ss.hasPermission('bbs:forum-post:query')")
    public CommonResult<PageResult<ForumPostRespVO>> getForumPostPage(@Valid ForumPostPageReqVO pageReqVO) {
        PageResult<ForumPostDO> pageResult = forumPostService.getForumPostPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ForumPostRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出论坛帖子 Excel")
    @PreAuthorize("@ss.hasPermission('bbs:forum-post:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportForumPostExcel(@Valid ForumPostPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ForumPostDO> list = forumPostService.getForumPostPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "论坛帖子.xls", "数据", ForumPostRespVO.class,
                        BeanUtils.toBean(list, ForumPostRespVO.class));
    }

}