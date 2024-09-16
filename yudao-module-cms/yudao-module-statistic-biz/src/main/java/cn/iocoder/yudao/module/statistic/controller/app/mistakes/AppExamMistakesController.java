package cn.iocoder.yudao.module.statistic.controller.app.mistakes;

import cn.iocoder.yudao.module.statistic.service.mistakes.CmsExamMistakesService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-16 0:57
 **/

@Tag(name = "用户 APP - Cms错题集")
@RestController
@RequestMapping("/mistakes")
@RequiredArgsConstructor
@Validated
@Slf4j
public class AppExamMistakesController {

    @Resource
    private CmsExamMistakesService cmsExamMistakesService;

    //@GetMapping("/chapter-list")
    //@Operation(summary = "获取错题集分类目录")
    //@PreAuthenticated
    //public CommonResult<List<AppMistakesChapterRespVO>> getChapterList() {
    //
    //    List<AppMistakesChapterRespVO> list = new ArrayList<>();
    //    return success(list);
    //}


}
