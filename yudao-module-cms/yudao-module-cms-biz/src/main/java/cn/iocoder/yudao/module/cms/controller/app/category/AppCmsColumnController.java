package cn.iocoder.yudao.module.cms.controller.app.category;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.app.category.vo.AppCmsColumnRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description Cms栏目分类
 * @date 2024-06-15 19:19
 **/
@Tag(name = "用户 APP - Cms栏目分类")
@RestController
@RequestMapping("/cms/category")
@Validated
public class AppCmsColumnController {

    @Resource
    private CmsColumnService columnManagerService;

    @GetMapping("/list")
    @Operation(summary = "获得Cms栏目列表")
    public CommonResult<List<AppCmsColumnRespVO>> getCmsCategoryList() {
        List<CmsColumnDO> list = columnManagerService.getEnableCategoryList();
        list.sort(Comparator.comparing(CmsColumnDO::getMyOrder));
        return success(BeanUtils.toBean(list, AppCmsColumnRespVO.class));
    }
}
