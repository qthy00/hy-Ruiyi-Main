package cn.iocoder.yudao.module.cms.controller.admin.staticize;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.cms.controller.admin.staticize.vo.CmsTemplateFuncVO;
import cn.iocoder.yudao.module.cms.controller.admin.staticize.vo.CmsTemplateTagVO;
import cn.iocoder.yudao.module.staticize.func.IFunction;
import cn.iocoder.yudao.module.staticize.tag.ITag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.w3c.dom.Attr;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 16:12
 **/
@Tag(name = "管理后台 - 静态化管理")
@RestController
@RequestMapping("/cms/staticize")
@Validated
public class CmsStaticizeController {

    @Resource
    private List<ITag> tags;

    @Resource
    private List<IFunction> functions;

    @GetMapping("/tags")
    @Operation(summary = "获取静态化自定义模板标签列表")
    @PreAuthorize("@ss.hasPermission('cms:staticize:query')")
    public CommonResult<List<CmsTemplateTagVO>> getTemplateTags() {

        List<CmsTemplateTagVO> respVO = tags.stream().map(tag -> {
            return new CmsTemplateTagVO()
                    .setName(tag.getName())
                    .setTagName(tag.getTagName())
                    .setDescription(tag.getDescription())
                    .setTagAttrs(tag.getTagAttrs())
                    .setDemoLink("//doc.saas.qthy.cc/doc.html#/help/template/label/" + tag.getTagName());
        }).toList();

        return success(respVO);
    }


    @GetMapping("/functions")
    @Operation(summary = "获取静态化自定义模板函数列表")
    @PreAuthorize("@ss.hasPermission('cms:staticize:query')")
    public CommonResult<List<CmsTemplateFuncVO>> getTemplateFunctions() {

        List<CmsTemplateFuncVO> respVO = functions.stream().map(func -> {
            return new CmsTemplateFuncVO()
                    .setFuncName(func.getFuncName())
                    .setDesc(func.getDesc())
                    .setFuncArgs(func.getFuncArgs())
                    .setAliases(func.getAliases())
                    .setDemoLink("//doc.saas.qthy.cc/doc.html#/help/template/functions/" + func.getFuncName());
        }).toList();

        return success(respVO);
    }
}
