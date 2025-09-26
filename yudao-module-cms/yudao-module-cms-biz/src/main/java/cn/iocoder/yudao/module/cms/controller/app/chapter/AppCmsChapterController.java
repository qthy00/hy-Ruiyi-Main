package cn.iocoder.yudao.module.cms.controller.app.chapter;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterRespVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterSimpleRespVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppMistakeChapterReqVO;
import cn.iocoder.yudao.module.cms.service.chapter.CmsChapterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2024-07-07 19:38
 **/
@Tag(name = "用户 APP - Cms章节")
@RestController
@RequestMapping("/cms/chapter")
@Validated
public class AppCmsChapterController {
    @Resource
    private CmsChapterService cmsChapterService;

    @GetMapping("/list")
    @Operation(summary = "根据科目id获取章节列表")
    public CommonResult<List<AppCmsChapterSimpleRespVO>> getChapterList(@RequestParam("subjectId")Long subjectId) {
        Long userId = getLoginUserId();
        List<AppCmsChapterSimpleRespVO> list = cmsChapterService.getListBySubIdWithoutSection(subjectId, userId);
        return success(list);
    }

    @GetMapping("/mistake-list")
    @Operation(summary = "根据科目id获取章节列表")
    public CommonResult<List<AppCmsChapterRespVO>> getMistakesChapterList(@ModelAttribute AppMistakeChapterReqVO reqVO) {
        List<AppCmsChapterRespVO> list = cmsChapterService.getMistakesChapterList(reqVO);
        return success(list);
    }
}
