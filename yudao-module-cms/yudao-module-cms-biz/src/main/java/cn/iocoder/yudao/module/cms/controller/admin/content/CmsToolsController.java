package cn.iocoder.yudao.module.cms.controller.admin.content;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.CmsToolsReqVO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.CmsToolsRespVO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.CmsToolsSimpleRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 文章控制器")
@RestController
@RequestMapping("/cms/tools")
@RequiredArgsConstructor
public class CmsToolsController {

    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    private final CmsToolsService toolsService;

    @GetMapping("/uncheck")
    @Operation(summary = "查询未审核的配方")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<PageResult<CmsToolsRespVO>> getUncheckPage(@Valid CmsToolsReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);

        return success(null);
    }



    @GetMapping("/simple-list")
    @Operation(summary = "获得工具精简列表")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<List<CmsToolsSimpleRespVO>> getToolSimpleList(@Valid CmsToolsReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        List<CmsToolsDO> list = toolsService.getToolsSimpleList();
        return success(BeanUtils.toBean(list, CmsToolsSimpleRespVO.class));
    }

}