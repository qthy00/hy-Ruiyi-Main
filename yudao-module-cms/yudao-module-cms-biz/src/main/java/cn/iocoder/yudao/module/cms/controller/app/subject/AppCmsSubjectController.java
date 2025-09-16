package cn.iocoder.yudao.module.cms.controller.app.subject;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    public CommonResult<List<AppCmsSubjectRespVO>> getCmsSubjectListByColumnId(@RequestParam("id")Long id) {
        List<CmsSubjectDO> list = cmsSubjectService.getSubjectsByCateId(id);
        return success(BeanUtils.toBean(list, AppCmsSubjectRespVO.class));
    }

    @GetMapping("/paper-info")
    @Operation(summary = "获得指定栏目下的科目考试信息")
    @Parameter(name = "id", description = "科目ID", required = true)
    public CommonResult<AppCmsPaperInfoRespVO> getSubjectInfo(@RequestParam("id")Long id) {
        CmsSubjectDO subject = cmsSubjectService.getSubjects(id);
        CmsSubjectWithChapterVO.SubjectInfo properties = subject.getProperties();

        return success(BeanUtils.toBean(properties, AppCmsPaperInfoRespVO.class));
    }

}
