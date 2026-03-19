package cn.iocoder.yudao.module.member.controller.admin.settings;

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

import cn.iocoder.yudao.module.member.controller.admin.settings.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.settings.MemberSettingsDO;
import cn.iocoder.yudao.module.member.service.settings.MemberSettingsService;

@Tag(name = "管理后台 - 会员设置配置")
@RestController
@RequestMapping("/member/settings")
@Validated
public class MemberSettingsController {

    @Resource
    private MemberSettingsService settingsService;

    @PostMapping("/create")
    @Operation(summary = "创建会员设置配置")
    @PreAuthorize("@ss.hasPermission('member:settings:create')")
    public CommonResult<Long> createSettings(@Valid @RequestBody MemberSettingsSaveReqVO createReqVO) {
        return success(settingsService.createSettings(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新会员设置配置")
    @PreAuthorize("@ss.hasPermission('member:settings:update')")
    public CommonResult<Boolean> updateSettings(@Valid @RequestBody MemberSettingsSaveReqVO updateReqVO) {
        settingsService.updateSettings(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除会员设置配置")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:settings:delete')")
    public CommonResult<Boolean> deleteSettings(@RequestParam("id") Long id) {
        settingsService.deleteSettings(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得会员设置配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:settings:query')")
    public CommonResult<MemberSettingsRespVO> getSettings(@RequestParam("id") Long id) {
        MemberSettingsDO settings = settingsService.getSettings(id);
        return success(BeanUtils.toBean(settings, MemberSettingsRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得会员设置配置分页")
    @PreAuthorize("@ss.hasPermission('member:settings:query')")
    public CommonResult<PageResult<MemberSettingsRespVO>> getSettingsPage(@Valid MemberSettingsPageReqVO pageReqVO) {
        PageResult<MemberSettingsDO> pageResult = settingsService.getSettingsPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MemberSettingsRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出会员设置配置 Excel")
    @PreAuthorize("@ss.hasPermission('member:settings:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportSettingsExcel(@Valid MemberSettingsPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MemberSettingsDO> list = settingsService.getSettingsPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "会员设置配置.xls", "数据", MemberSettingsRespVO.class,
                        BeanUtils.toBean(list, MemberSettingsRespVO.class));
    }

}