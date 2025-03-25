package cn.iocoder.yudao.module.search.controller.app;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.search.service.SearchDynamicPageType;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Length;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import cn.iocoder.yudao.module.cms.service.dynamicPage.DynamicsPageService;

import java.io.IOException;
import java.util.Map;

@Tag(name = "用户APP - 搜索动态页面")
@Slf4j
@RestController
@RequiredArgsConstructor
public class AppCmsSearchController {

    private final DynamicsPageService dynamicPageService;

    @GetMapping(SearchDynamicPageType.REQUEST_PATH)
    @Parameters({
            @Parameter(name = "q", description = "搜索词", required = false),
            @Parameter(name = "sid", description = "站点编号", required = true),
            @Parameter(name = "pp", description = "发布管道", required = true),
            @Parameter(name = "ot", description = "是否为标题", required = false),
            @Parameter(name = "ct", description = "内容类型", required = false),
            @Parameter(name = "page", description = "页码", required = false),
            @Parameter(name = "preview", description = "是否预览", required = false),
    })
    public void searchPage(@RequestParam(value ="q", required = false, defaultValue = "") @Length(max = 50) String query,
                              @RequestParam("sid") Long siteId,
                              @RequestParam("pp") String publishPipeCode,
                              @RequestParam(value = "ot", required = false ,defaultValue = "false") Boolean onlyTitle,
                              @RequestParam(value = "ct", required = false) String contentType,
                              @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                              @RequestParam(required = false, defaultValue = "false") Boolean preview,
                              HttpServletResponse response)
            throws IOException {

        Map<String, String> parameters = ServletUtils.getParameters();

        this.dynamicPageService.generateDynamicPage(SearchDynamicPageType.TYPE,
                siteId, publishPipeCode, preview, parameters, response);
    }
}
