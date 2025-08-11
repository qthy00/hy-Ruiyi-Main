package cn.iocoder.yudao.module.member.controller.admin.agreement;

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

import cn.iocoder.yudao.module.member.controller.admin.agreement.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.agreement.AgreementRecordDO;
import cn.iocoder.yudao.module.member.service.agreement.AgreementRecordService;

@Tag(name = "管理后台 - 用户签署协议记录")
@RestController
@RequestMapping("/member/agreement-record")
@Validated
public class AgreementRecordController {

    @Resource
    private AgreementRecordService agreementRecordService;

    @PostMapping("/create")
    @Operation(summary = "创建用户签署协议记录")
    @PreAuthorize("@ss.hasPermission('member:agreement-record:create')")
    public CommonResult<Long> createAgreementRecord(@Valid @RequestBody AgreementRecordSaveReqVO createReqVO) {
        return success(agreementRecordService.createAgreementRecord(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户签署协议记录")
    @PreAuthorize("@ss.hasPermission('member:agreement-record:update')")
    public CommonResult<Boolean> updateAgreementRecord(@Valid @RequestBody AgreementRecordSaveReqVO updateReqVO) {
        agreementRecordService.updateAgreementRecord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户签署协议记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:agreement-record:delete')")
    public CommonResult<Boolean> deleteAgreementRecord(@RequestParam("id") Long id) {
        agreementRecordService.deleteAgreementRecord(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户签署协议记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:agreement-record:query')")
    public CommonResult<AgreementRecordRespVO> getAgreementRecord(@RequestParam("id") Long id) {
        AgreementRecordDO agreementRecord = agreementRecordService.getAgreementRecord(id);
        return success(BeanUtils.toBean(agreementRecord, AgreementRecordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户签署协议记录分页")
    @PreAuthorize("@ss.hasPermission('member:agreement-record:query')")
    public CommonResult<PageResult<AgreementRecordRespVO>> getAgreementRecordPage(@Valid AgreementRecordPageReqVO pageReqVO) {
        PageResult<AgreementRecordDO> pageResult = agreementRecordService.getAgreementRecordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AgreementRecordRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户签署协议记录 Excel")
    @PreAuthorize("@ss.hasPermission('member:agreement-record:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportAgreementRecordExcel(@Valid AgreementRecordPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AgreementRecordDO> list = agreementRecordService.getAgreementRecordPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户签署协议记录.xls", "数据", AgreementRecordRespVO.class,
                        BeanUtils.toBean(list, AgreementRecordRespVO.class));
    }

}