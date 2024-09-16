package cn.iocoder.yudao.module.statistic.controller.app.record;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.annotations.PreAuthenticated;
import cn.iocoder.yudao.module.statistic.controller.app.record.vo.AppAnswerRecordsSaveReqVO;
import cn.iocoder.yudao.module.statistic.service.record.CmsAnswerRecordsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-13 22:28
 **/
@Tag(name = "用户 APP - Cms题目")
@RestController
@RequestMapping("/exercise")
@RequiredArgsConstructor
@Validated
@Slf4j
public class AppAnswerRecordsController {

    @Resource
    private CmsAnswerRecordsService cmsAnswerRecordsService;

    @PostMapping("/create-records")
    @Operation(summary = "创建做题记录")
    @PreAuthenticated
    public CommonResult<Boolean> createRecords(@RequestBody AppAnswerRecordsSaveReqVO createReqVO) {
        return success(cmsAnswerRecordsService.createExerciseRecords(createReqVO));
    }

    @PutMapping("/update-records")
    @Operation(summary = "更新做题记录")
    @PreAuthenticated
    public CommonResult<Boolean> updateRecords(@RequestBody AppAnswerRecordsSaveReqVO updateReqVO) {
        return success(cmsAnswerRecordsService.updateExerciseRecords(updateReqVO));
    }
}
