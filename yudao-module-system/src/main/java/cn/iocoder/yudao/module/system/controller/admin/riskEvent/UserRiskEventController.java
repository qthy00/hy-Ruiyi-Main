package cn.iocoder.yudao.module.system.controller.admin.riskEvent;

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

import cn.iocoder.yudao.module.system.controller.admin.riskEvent.vo.*;
import cn.iocoder.yudao.module.system.dal.dataobject.riskEvent.UserRiskEventDO;
import cn.iocoder.yudao.module.system.service.riskEvent.UserRiskEventService;

@Tag(name = "管理后台 - 用户风险行为")
@RestController
@RequestMapping("/system/user-risk-event")
@Validated
public class UserRiskEventController {

    @Resource
    private UserRiskEventService userRiskEventService;

    @PostMapping("/create")
    @Operation(summary = "创建用户风险行为")
    @PreAuthorize("@ss.hasPermission('system:user-risk-event:create')")
    public CommonResult<Long> createUserRiskEvent(@Valid @RequestBody UserRiskEventSaveReqVO createReqVO) {
        return success(userRiskEventService.createUserRiskEvent(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户风险行为")
    @PreAuthorize("@ss.hasPermission('system:user-risk-event:update')")
    public CommonResult<Boolean> updateUserRiskEvent(@Valid @RequestBody UserRiskEventSaveReqVO updateReqVO) {
        userRiskEventService.updateUserRiskEvent(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户风险行为")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:user-risk-event:delete')")
    public CommonResult<Boolean> deleteUserRiskEvent(@RequestParam("id") Long id) {
        userRiskEventService.deleteUserRiskEvent(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户风险行为")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:user-risk-event:query')")
    public CommonResult<UserRiskEventRespVO> getUserRiskEvent(@RequestParam("id") Long id) {
        UserRiskEventDO userRiskEvent = userRiskEventService.getUserRiskEvent(id);
        return success(BeanUtils.toBean(userRiskEvent, UserRiskEventRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户风险行为分页")
    @PreAuthorize("@ss.hasPermission('system:user-risk-event:query')")
    public CommonResult<PageResult<UserRiskEventRespVO>> getUserRiskEventPage(@Valid UserRiskEventPageReqVO pageReqVO) {
        PageResult<UserRiskEventDO> pageResult = userRiskEventService.getUserRiskEventPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, UserRiskEventRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户风险行为 Excel")
    @PreAuthorize("@ss.hasPermission('system:user-risk-event:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportUserRiskEventExcel(@Valid UserRiskEventPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<UserRiskEventDO> list = userRiskEventService.getUserRiskEventPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户风险行为.xls", "数据", UserRiskEventRespVO.class,
                        BeanUtils.toBean(list, UserRiskEventRespVO.class));
    }

}