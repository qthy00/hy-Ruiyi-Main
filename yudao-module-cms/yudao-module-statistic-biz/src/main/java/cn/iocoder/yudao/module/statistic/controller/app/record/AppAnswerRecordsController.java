package cn.iocoder.yudao.module.statistic.controller.app.record;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.statistic.controller.app.record.vo.AppAnswerRecordsSaveReqVO;
import cn.iocoder.yudao.module.statistic.controller.app.record.vo.AppAnswerStatsReqVO;
import cn.iocoder.yudao.module.statistic.service.record.CmsAnswerRecordsService;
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

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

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
    private CmsAnswerRecordsService cmsAnswerRecordsService;

    @PostMapping("/record")
    @Operation(summary = "创建做题记录")
    public CommonResult<Boolean> createRecords(@RequestBody AppAnswerRecordsSaveReqVO createReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        createReqVO.setUserId(userId);
        return success(cmsAnswerRecordsService.createExerciseRecords(createReqVO));
    }

    @PostMapping("/batch-stats")
    @Operation(summary = "批量统计")
    public CommonResult<Boolean> submitBatchStats(@RequestBody AppAnswerStatsReqVO reqVO) {
        return success(true);
    }


}
