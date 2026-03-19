package cn.iocoder.yudao.module.bbs.controller.admin.reply;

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
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;

import cn.iocoder.yudao.module.bbs.controller.admin.reply.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.reply.ForumReplyDO;
import cn.iocoder.yudao.module.bbs.service.reply.ForumReplyService;

@Tag(name = "管理后台 - 论坛回复")
@RestController
@RequestMapping("/bbs/reply")
@Validated
public class ReplyController {

    @Resource
    private ForumReplyService forumReplyService;

    @PostMapping("/create")
    @Operation(summary = "创建论坛回复")
    @PreAuthorize("@ss.hasPermission('bbs:reply:create')")
    public CommonResult<Long> createReply(@Valid @RequestBody ReplySaveReqVO createReqVO) {
        return success(forumReplyService.createReply(createReqVO, getClientIP()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新论坛回复")
    @PreAuthorize("@ss.hasPermission('bbs:reply:update')")
    public CommonResult<Boolean> updateReply(@Valid @RequestBody ReplySaveReqVO updateReqVO) {
        forumReplyService.updateReply(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除论坛回复")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('bbs:reply:delete')")
    public CommonResult<Boolean> deleteReply(@RequestParam("id") Long id) {
        forumReplyService.deleteReply(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得论坛回复")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('bbs:reply:query')")
    public CommonResult<ReplyRespVO> getReply(@RequestParam("id") Long id) {
        ForumReplyDO reply = forumReplyService.getReply(id);
        return success(BeanUtils.toBean(reply, ReplyRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得论坛回复分页")
    @PreAuthorize("@ss.hasPermission('bbs:reply:query')")
    public CommonResult<PageResult<ReplyRespVO>> getReplyPage(@Valid ReplyPageReqVO pageReqVO) {
        PageResult<ForumReplyDO> pageResult = forumReplyService.getReplyPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ReplyRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出论坛回复 Excel")
    @PreAuthorize("@ss.hasPermission('bbs:reply:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportReplyExcel(@Valid ReplyPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ForumReplyDO> list = forumReplyService.getReplyPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "论坛回复.xls", "数据", ReplyRespVO.class,
                        BeanUtils.toBean(list, ReplyRespVO.class));
    }

}