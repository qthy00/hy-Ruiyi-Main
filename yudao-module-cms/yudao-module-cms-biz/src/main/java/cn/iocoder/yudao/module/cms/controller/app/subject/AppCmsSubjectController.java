package cn.iocoder.yudao.module.cms.controller.app.subject;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.collection.ArrayUtils;
import cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectWithChapterVO;
import cn.iocoder.yudao.module.cms.controller.app.subject.vo.AppCmsPaperInfoRespVO;
import cn.iocoder.yudao.module.cms.controller.app.subject.vo.AppCmsSubjectRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description  Cms标签控制器
 * @date 2024-06-16 15:29
 **/

@Tag(name = "用户 APP - Cms标签")
@RestController
@RequestMapping("/cms/subject")
@Validated
public class AppCmsSubjectController {

    @Resource
    private CmsSubjectService cmsSubjectService;

    @GetMapping("/list")
    @Operation(summary = "获得指定栏目下的科目列表")
    @Parameter(name = "id", description = "栏目编号", required = true)
    @PermitAll
    public CommonResult<List<AppCmsSubjectRespVO>> getCmsSubjectListByColumnId(@RequestParam("id")Long id) {
        List<CmsSubjectDO> list = cmsSubjectService.getSubjectsByCateId(id);
        return success(BeanUtils.toBean(list, AppCmsSubjectRespVO.class));
    }

    @GetMapping("/paper-info")
    @Operation(summary = "获得指定科目下的科目考试信息")
    @Parameter(name = "id", description = "科目ID", required = true)
    public CommonResult<AppCmsPaperInfoRespVO> getSubjectInfo(@RequestParam("id")Long id) {
        CmsSubjectDO subject = cmsSubjectService.getSubjects(id);
        CmsSubjectWithChapterVO.SubjectInfo properties = subject.getProperties();
        return success(BeanUtils.toBean(properties, AppCmsPaperInfoRespVO.class));
    }

    @GetMapping("/question-type")
    @Operation(summary = "获得指定科目下的题型")
    @Parameter(name = "id", description = "科目ID", required = true)
    public CommonResult<List<Integer>> getQuestionType(@RequestParam("id")Long id) {
        List<Integer> types = cmsSubjectService.getQuestionType(id);
        return success(types);
    }



    @GetMapping("/exam-info")
    @Operation(summary = "获得指定栏目下的科目考试信息")
    @Parameter(name = "id", description = "栏目ID", required = true)
    public CommonResult<AppCmsPaperInfoRespVO> getExamInfo(@RequestParam("id")Long id) {

        List<CmsSubjectDO> list = cmsSubjectService.getSubjectsByCateId(id);
        if (list == null || list.isEmpty()) {
            return success(new AppCmsPaperInfoRespVO());
        }

        LocalDateTime examTime = null;
        LocalDateTime scoreTime = null;
        LocalDateTime registerStart = null;
        LocalDateTime registerEnd = null;

        for (CmsSubjectDO subject : list){
            CmsSubjectWithChapterVO.SubjectInfo properties = subject.getProperties();
            if(properties == null) continue;

            LocalDateTime currentExam = LocalDateTimeUtils.parseDateTime(properties.getExamTime());
            LocalDateTime currentScore = LocalDateTimeUtils.parseDateTime(properties.getScoreTime());
            LocalDateTime currentRegisterStart = LocalDateTimeUtils.parseDateTime(ArrayUtils.get(properties.getRegisterTime(), 0));
            LocalDateTime currentRegisterEnd = LocalDateTimeUtils.parseDateTime(ArrayUtils.get(properties.getRegisterTime(), 1));

            examTime = LocalDateTimeUtils.min(examTime, currentExam);
            scoreTime = LocalDateTimeUtils.min(scoreTime, currentScore);
            registerStart = LocalDateTimeUtils.min(registerStart, currentRegisterStart);
            registerEnd = LocalDateTimeUtils.max(registerEnd, currentRegisterEnd);
        }

        AppCmsPaperInfoRespVO respVO = new AppCmsPaperInfoRespVO()
                .setExamTimes(examTime)
                .setScoreTimes(scoreTime)
                .setRegisterTimes(new LocalDateTime[]{registerStart, registerEnd});
        return success(respVO);
    }


}
