package cn.iocoder.yudao.module.tools.controller.app.mentalTest.record;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.QuestionnaireRespVO;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.record.vo.AppTestRecordRespVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.testSession.TestSessionDO;
import cn.iocoder.yudao.module.tools.enums.questionnaire.QuestionnaireTypeEnum;
import cn.iocoder.yudao.module.tools.service.testSession.TestSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.record.ContinueRecord;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/26 06:03
 **/
@Tag(name = "用户 App - 用户测试记录")
@RestController
@RequestMapping("/tools/test-records")
@Validated
@Slf4j
@RequiredArgsConstructor
public class AppTestRecordController {

    private final TestSessionService testService;

    @GetMapping("/page")
    @Operation(summary = "获取测试题")
    public CommonResult<PageResult<AppTestRecordRespVO>> getQuestionnaire(PageParam pageParam) {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();
        PageResult<TestSessionDO> pageResult = testService.getTestSessionPageByUserId(userId, siteId, pageParam);
        if(CollUtil.isEmpty(pageResult.getList())){
            return success(new PageResult<>(new ArrayList<>(), pageResult.getTotal()));
        }

        List<AppTestRecordRespVO> voList = new ArrayList<>();
        pageResult.getList().forEach(testSessionDO -> {
            if(ObjectUtil.isEmpty(testSessionDO.getSubmittedTime())) {
                return;
            }
            AppTestRecordRespVO vo = new AppTestRecordRespVO();
            vo.setSessionId(testSessionDO.getId());
            vo.setTestName(QuestionnaireTypeEnum.getLabelByType(testSessionDO.getTestType()));
            vo.setTestTime(testSessionDO.getTestTime()).setSubmittedTime(testSessionDO.getSubmittedTime());
            vo.setResultType(testSessionDO.getResultType());
            voList.add( vo);
        });

        return success(new PageResult<>(voList, pageResult.getTotal()));
    }
}
