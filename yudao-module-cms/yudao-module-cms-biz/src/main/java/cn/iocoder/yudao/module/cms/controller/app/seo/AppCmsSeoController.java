package cn.iocoder.yudao.module.cms.controller.app.seo;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.cms.controller.app.seo.vo.AppSeoReqVO;
import cn.iocoder.yudao.module.cms.service.baidu.BaiduPushService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description  SEO控制器
 * @date 2026/1/18 14:08
 **/
@Tag(name = "用户 APP - SEO控制器")
@RestController
@RequestMapping("/cms/seo")
@Validated
@RequiredArgsConstructor
public class AppCmsSeoController {

    private final BaiduPushService baiduPushService;

    @PostMapping("/baidu_push")
    @Operation(summary = "百度推送")
    @PermitAll
    public CommonResult<BaiduPushService.BaiduPushResult> pushToBaidu(@RequestBody @Valid AppSeoReqVO reqVO) {
        return success(this.baiduPushService.pushUrl(reqVO));
    }
}
