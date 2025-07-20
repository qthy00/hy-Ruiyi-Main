package cn.iocoder.yudao.module.member.controller.admin.tool;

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

import cn.iocoder.yudao.module.member.controller.admin.tool.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.tool.MemberToolAccessDO;
import cn.iocoder.yudao.module.member.service.tool.MemberToolAccessService;

@Tag(name = "管理后台 - 用户工具访问记录")
@RestController
@RequestMapping("/member/tool/access")
@Validated
public class MemberToolAccessController {

    @Resource
    private MemberToolAccessService toolAccessService;

    @PutMapping("/update")
    @Operation(summary = "更新用户工具访问记录")
    @PreAuthorize("@ss.hasPermission('member:tool-access:update')")
    public CommonResult<Boolean> updateToolAccess(@Valid @RequestBody MemberToolAccessSaveReqVO updateReqVO) {
        toolAccessService.updateToolAccess(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户工具访问记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:tool-access:delete')")
    public CommonResult<Boolean> deleteToolAccess(@RequestParam("id") Long id) {
        toolAccessService.deleteToolAccess(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户工具访问记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:tool-access:query')")
    public CommonResult<MemberToolAccessRespVO> getToolAccess(@RequestParam("id") Long id) {
        MemberToolAccessDO toolAccess = toolAccessService.getToolAccess(id);
        return success(BeanUtils.toBean(toolAccess, MemberToolAccessRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户工具访问记录分页")
    @PreAuthorize("@ss.hasPermission('member:tool-access:query')")
    public CommonResult<PageResult<MemberToolAccessRespVO>> getToolAccessPage(@Valid MemberToolAccessPageReqVO pageReqVO) {
        PageResult<MemberToolAccessDO> pageResult = toolAccessService.getToolAccessPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MemberToolAccessRespVO.class));
    }


}