package cn.iocoder.yudao.module.cms.controller.admin.customForm;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.customForm.vo.CmsCustomFormPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.customForm.vo.CmsCustomFormRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.customForm.vo.CmsCustomFormSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;
import cn.iocoder.yudao.module.cms.service.customForm.CmsCustomFormService;
import cn.iocoder.yudao.module.cms.service.customForm.rule.ICustomFormLimitRule;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 自定义表单")
@RestController
@RequestMapping("/cms/custom-form")
@Validated
@RequiredArgsConstructor
public class CmsCustomFormController {

    private final CmsCustomFormService customFormService;

    private final CmsPublishPipeService publishPipeService;

    private final List<ICustomFormLimitRule> limitRules;

    @GetMapping("/limit_rules")
    @Operation(summary = "规则校验")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:query')")
    public CommonResult<List<Map<String, String>>> getLimitRules() {
        List<Map<String, String>> list = this.limitRules.stream()
                .map(t -> Map.of("id", t.getId(), "name", t.getName()))
                .toList();
        return success(list);
    }


    @PostMapping("/create")
    @Operation(summary = "创建自定义表单")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:create')")
    public CommonResult<Long> createCustomForm(@Valid @RequestBody CmsCustomFormSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(customFormService.createCustomForm(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新自定义表单")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:update')")
    public CommonResult<Boolean> updateCustomForm(@Valid @RequestBody CmsCustomFormSaveReqVO updateReqVO) {
        customFormService.updateCustomForm(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除自定义表单")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:custom-form:delete')")
    public CommonResult<Boolean> deleteCustomForm(@RequestParam("ids") List<Long> ids) {
        customFormService.deleteCustomForm(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得自定义表单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:query')")
    public CommonResult<CmsCustomFormRespVO> getCustomForm(@RequestParam("id") Long id) {
        CmsCustomFormDO customForm = customFormService.getCustomForm(id);
        CmsCustomFormRespVO respVO = BeanUtils.toBean(customForm, CmsCustomFormRespVO.class);
        List<Map<String, String>> templates = this.publishPipeService.getPublishPipeList(customForm.getSiteId())
                .stream().map(pp -> Map.of(
                        "name", pp.getName(),
                        "code", pp.getCode(),
                        "template", customForm.getTemplates().getOrDefault(pp.getCode(), "")
                )).toList();
        respVO.setTemplates(templates);
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得自定义表单分页")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:query')")
    public CommonResult<PageResult<CmsCustomFormRespVO>> getCustomFormPage(@Valid CmsCustomFormPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<CmsCustomFormDO> pageResult = customFormService.getCustomFormPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsCustomFormRespVO.class));
    }


    @GetMapping("/publish")
    @Operation(summary = "发布自定义表单")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:publish')")
    @Parameter(name = "ids", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> publish(@RequestParam("ids") List<Long> ids) {
        customFormService.publishCustomForms(ids);
        return success(true);
    }

    @GetMapping("/offline")
    @Operation(summary = "下线自定义表单")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:offline')")
    @Parameter(name = "ids", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> offline(@RequestParam("ids") List<Long> ids) throws IOException {
        customFormService.offlineCustomForms(ids);
        return success(true);
    }

}