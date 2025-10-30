package cn.iocoder.yudao.module.activation.controller.admin.code;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeOpReqVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodePageReqVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeRespVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeSaveReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeDO;
import cn.iocoder.yudao.module.activation.service.code.ActivationCodeBatchService;
import cn.iocoder.yudao.module.activation.service.code.ActivationCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 激活码管理")
@RestController
@RequestMapping("/activation/code")
@Validated
public class ActivationCodeController {

    @Resource
    private ActivationCodeService codeService;

    @Resource
    private ActivationCodeBatchService codeBatchService;

    @PostMapping("/create")
    @Operation(summary = "创建激活码")
    @PreAuthorize("@ss.hasPermission('activation:code-batch:create')")
    public CommonResult<Boolean> createCodeBatch(@Valid @RequestBody ActivationCodeSaveReqVO reqVO) {
        reqVO.setUserId(getLoginUserId());
        codeBatchService.createCode(reqVO);
        return success(true);
    }

    @PutMapping("/frozen")
    @Operation(summary = "激活码的冻结操作")
    @PreAuthorize("@ss.hasPermission('activation:code:update')")
    public CommonResult<Boolean> updateCode(@Valid @RequestBody ActivationCodeOpReqVO updateReqVO) {
        codeService.updateCode(updateReqVO);
        return success(true);
    }

    @PutMapping("/invalid")
    @Operation(summary = "激活码的冻结操作")
    @PreAuthorize("@ss.hasPermission('activation:code:update')")
    @Parameter(name = "ids", description = "编号", required = true)
    public CommonResult<Boolean> invalidCode(@RequestParam("ids") @NotEmpty List<Long> ids) {
        codeService.invalidCode(ids);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除激活码")
    @PreAuthorize("@ss.hasPermission('activation:code:delete')")
    public CommonResult<Boolean> deleteCodeList(@RequestParam("ids") List<Long> ids) {
        codeService.deleteCodeListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得激活码")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('activation:code:query')")
    public CommonResult<ActivationCodeRespVO> getCode(@RequestParam("id") Long id) {
        ActivationCodeDO code = codeService.getCode(id);
        return success(BeanUtils.toBean(code, ActivationCodeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得激活码分页")
    @PreAuthorize("@ss.hasPermission('activation:code:query')")
    public CommonResult<PageResult<ActivationCodeRespVO>> getCodePage(@Valid ActivationCodePageReqVO pageReqVO) {
        PageResult<ActivationCodeDO> pageResult = codeService.getCodePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ActivationCodeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出激活码 Excel")
    @PreAuthorize("@ss.hasPermission('activation:code:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCodeExcel(@Valid ActivationCodePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ActivationCodeDO> list = codeService.getCodePage(pageReqVO).getList();
        String filename = "激活码" + list.getFirst().getBatchId() + "批次.xls";

        // 导出 Excel
        ExcelUtils.write(response, filename, "数据", ActivationCodeRespVO.class,
                BeanUtils.toBean(list, ActivationCodeRespVO.class));
    }

}