package cn.iocoder.yudao.module.cms.member.controller.app.qBank.record;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.member.controller.app.qBank.record.vo.AppAnswerRecordsSaveReqVO;
import cn.iocoder.yudao.module.cms.member.controller.app.qBank.record.vo.AppAnswerStatsReqVO;
import cn.iocoder.yudao.module.cms.member.controller.app.qBank.record.vo.AppQuestionAnswerRespVO;
import cn.iocoder.yudao.module.cms.member.service.qBank.record.QBankMemberRecordsService;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import cn.iocoder.yudao.module.member.controller.admin.tool.vo.MemberToolAccessRespVO;
import cn.iocoder.yudao.module.member.service.tool.MemberToolAccessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-13 22:28
 **/
@Tag(name = "用户 APP - Cms题目")
@RestController
@RequestMapping("/member/qBank")
@RequiredArgsConstructor
@Validated
@Slf4j
public class AppAnswerRecordsController {

    @Resource
    private QBankMemberRecordsService qBankMemberRecordsService;

    @Resource
    private MemberToolAccessService toolAccessService;

    @Resource
    private CmsToolsService toolsService;

    @PostMapping("/record")
    @Operation(summary = "创建做题记录")
    public CommonResult<List<AppQuestionAnswerRespVO>> createRecords(@RequestBody AppAnswerRecordsSaveReqVO createReqVO) {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();

        MemberToolAccessRespVO toolAccess = toolAccessService.updateToolAccessDecrement(createReqVO.getToolId(), userId, siteId);
        if(toolAccess != null) {
            CmsToolsDO tool = toolsService.dao().getById(createReqVO.getToolId());
            long limit = tool != null ? tool.getTrialNum() : 20;

            if("trial".equals(toolAccess.getType())){
                Long count = qBankMemberRecordsService.selectCountByCategoryId(createReqVO.getCategoryId(), userId);
                if(count > (limit - 1)) {
                    return error(1_030_001_404, "试用次数已用完，请购买完整版。");
                }
            }
        }

        createReqVO.setUserId(userId);
        List<AppQuestionAnswerRespVO> records = qBankMemberRecordsService.createExerciseRecords(createReqVO);
        return success(records);
    }

    @PostMapping("/batch-stats")
    @Operation(summary = "批量统计")
    public CommonResult<Boolean> submitBatchStats(@RequestBody AppAnswerStatsReqVO reqVO) {
        return success(true);
    }


}
