package cn.iocoder.yudao.module.member.controller.admin.vip;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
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

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.member.controller.admin.vip.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.vip.MemberVipTypeDO;
import cn.iocoder.yudao.module.member.service.vip.MemberVipTypeService;

@Tag(name = "管理后台 - 会员VIP类型")
@RestController
@RequestMapping("/member/vip-type")
@Validated
public class MemberVipTypeController {

    @Resource
    private MemberVipTypeService vipTypeService;

    @PostMapping("/create")
    @Operation(summary = "创建会员VIP类型")
    @PreAuthorize("@ss.hasPermission('member:vip-type:create')")
    public CommonResult<Long> createVipType(@Valid @RequestBody MemberVipTypeSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(vipTypeService.createVipType(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新会员VIP类型")
    @PreAuthorize("@ss.hasPermission('member:vip-type:update')")
    public CommonResult<Boolean> updateVipType(@Valid @RequestBody MemberVipTypeSaveReqVO updateReqVO) {
        vipTypeService.updateVipType(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除会员VIP类型")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:vip-type:delete')")
    public CommonResult<Boolean> deleteVipType(@RequestParam("id") Long id) {
        vipTypeService.deleteVipType(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得会员VIP类型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:vip-type:query')")
    public CommonResult<MemberVipTypeRespVO> getVipType(@RequestParam("id") Long id) {
        MemberVipTypeDO vipType = vipTypeService.getVipType(id);
        return success(BeanUtils.toBean(vipType, MemberVipTypeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得会员VIP类型分页")
    @PreAuthorize("@ss.hasPermission('member:vip-type:query')")
    public CommonResult<PageResult<MemberVipTypeRespVO>> getVipTypePage(@Valid MemberVipTypePageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<MemberVipTypeDO> pageResult = vipTypeService.getVipTypePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MemberVipTypeRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得会员VIP类型分页")
    @PreAuthorize("@ss.hasPermission('member:vip-type:query')")
    public CommonResult<List<MemberVipTypeRespVO>> getVipTypeList() {
        Long siteId = ServletUtils.getCurrentSite();
        List<MemberVipTypeDO> pageResult = vipTypeService.getVipTypeList(siteId);
        return success(BeanUtils.toBean(pageResult, MemberVipTypeRespVO.class));
    }


}