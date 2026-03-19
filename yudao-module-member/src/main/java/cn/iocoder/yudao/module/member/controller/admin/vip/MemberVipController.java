package cn.iocoder.yudao.module.member.controller.admin.vip;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.member.controller.admin.vip.vo.*;
import cn.iocoder.yudao.module.member.service.vip.MemberVipService;

@Tag(name = "管理后台 - 会员VIP管理")
@RestController
@RequestMapping("/member/vip")
@Validated
public class MemberVipController {

    @Resource
    private MemberVipService memberVipService;

    @PostMapping("/create")
    @Operation(summary = "创建会员VIP管理")
    @PreAuthorize("@ss.hasPermission('member:vip:create')")
    public CommonResult<Long> createMemberVip(@Valid @RequestBody MemberVipSaveReqVO createReqVO) {
        return success(1L);
    }



}