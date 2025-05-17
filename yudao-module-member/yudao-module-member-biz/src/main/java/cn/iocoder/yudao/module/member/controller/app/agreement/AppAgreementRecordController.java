package cn.iocoder.yudao.module.member.controller.app.agreement;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.admin.agreement.vo.AgreementRecordPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.agreement.vo.AgreementRecordRespVO;
import cn.iocoder.yudao.module.member.controller.admin.agreement.vo.AgreementRecordSaveReqVO;
import cn.iocoder.yudao.module.member.controller.app.agreement.vo.AgreementRespVO;
import cn.iocoder.yudao.module.member.dal.dataobject.agreement.AgreementRecordDO;
import cn.iocoder.yudao.module.member.service.agreement.AgreementRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 用户签署协议记录")
@RestController
@RequestMapping("/member/agreement-record")
@Validated
public class AppAgreementRecordController {

    @Resource
    private AgreementRecordService agreementRecordService;

    @GetMapping("/sign")
    @Operation(summary = "用户签署协议")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> createAgreementRecord(@RequestParam("id") Long id) {
        agreementRecordService.signedAgreement(id);
        return success(true);
    }

    @GetMapping("/detail")
    @Operation(summary = "获得协议详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<AgreementRespVO> getAgreementDetail(@RequestParam("id") Long id) {
        AgreementRespVO content = agreementRecordService.getAgreementDetail(id);
        return success(content);
    }

    @GetMapping("/list")
    @Operation(summary = "获得用户签署协议记录列表")
    public CommonResult<List<AgreementRecordRespVO>> getAgreementRecordList() {
        Long userId = getLoginUserId();
        List<AgreementRecordDO> result = agreementRecordService.getAgreementRecordListByUserId(userId);
        return success(BeanUtils.toBean(result, AgreementRecordRespVO.class));
    }

}