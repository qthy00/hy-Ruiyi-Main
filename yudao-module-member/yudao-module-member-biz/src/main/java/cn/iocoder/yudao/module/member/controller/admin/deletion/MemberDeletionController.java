package cn.iocoder.yudao.module.member.controller.admin.deletion;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.member.controller.admin.deletion.vo.*;
import cn.iocoder.yudao.module.member.service.deletion.MemberDeletionService;

@Tag(name = "管理后台 - 会员注销日志")
@RestController
@RequestMapping("/member/deletion")
@Validated
public class MemberDeletionController {

    @Resource
    private MemberDeletionService deletionService;

    @PostMapping("/create")
    @Operation(summary = "创建会员注销日志")
    @PreAuthorize("@ss.hasPermission('member:deletion:create')")
    public CommonResult<Long> createDeletion(@Valid @RequestBody MemberDeletionSaveReqVO createReqVO) {
        return success(deletionService.createDeletion(createReqVO));
    }

}