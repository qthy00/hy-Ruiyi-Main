package cn.iocoder.yudao.module.cms.controller.app.subject;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectRespVO;
import cn.iocoder.yudao.module.cms.controller.app.subject.vo.AppCmsSubjectRespVO;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import io.swagger.v3.oas.annotations.Operation;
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
    @Operation(summary = "获得指定栏目下的Cms标签列表")
    public CommonResult<List<AppCmsSubjectRespVO>> getCmsTagListByColumnId(@RequestParam("id")Long id, @RequestParam("siteId")Long siteId) {
        List<CmsSubjectRespVO> list = cmsSubjectService.getSubjectsByCateId(id);
        return success(BeanUtils.toBean(list, AppCmsSubjectRespVO.class));
    }
}
