package cn.iocoder.yudao.module.cms.controller.app.content;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsMbtiService;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户APP - 内容信息")
@RestController
@RequestMapping("/cms/content")
@Validated
@RequiredArgsConstructor
public class AppCmsContentController {

    private final CmsContentService contentService;

    private final AdminUserApi adminUserApi;

    private final CmsMbtiService mbtiService;


    @PostMapping
    @Operation(summary = "新增内容")
    @PermitAll
    @Parameters({
            @Parameter(name = "contentType", description = "内容类型", required = true),
            @Parameter(name = "userId", description = "用户编号", required = true)
    })
    public CommonResult<String> createContent(@RequestParam("contentType") String contentType,
                                              @RequestParam("userId") Long userId,
                                              HttpServletRequest request) throws IOException {

        AdminUserRespDTO user = adminUserApi.getUser(userId);
        IContentType ct = ContentCoreUtils.getContentType(contentType);
        IContent<?> content = ct.readFrom(request.getInputStream());
        content.setOperator(user);
        AsyncTask task = this.contentService.addContent(content);
        return success(task.getTaskId());
    }



    @PostMapping("/custom_delete")
    @Operation(summary = "归档待审核表信息")
    @PermitAll
    @TenantIgnore
    @Parameters({
            @Parameter(name = "tableName", description = "数据表名", required = true),
            @Parameter(name = "id", description = "数据ID", required = true)
    })
    public CommonResult<Boolean> customDeleteContent(@RequestParam("tableName") String tableName,
                                                    @RequestParam("id") Long id) {

        contentService.customDeleteContent(tableName, id);
        return success(true);
    }


    @PostMapping("/test")
    @Operation(summary = "测试")
    @PermitAll
    public CommonResult<Boolean> test() {

        mbtiService.addQuestion();
        return success(true);
    }





}