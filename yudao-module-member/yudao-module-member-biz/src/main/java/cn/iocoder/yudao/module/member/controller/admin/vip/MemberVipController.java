package cn.iocoder.yudao.module.member.controller.admin.vip;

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

import cn.iocoder.yudao.module.member.controller.admin.vip.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.vip.MemberVipDO;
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