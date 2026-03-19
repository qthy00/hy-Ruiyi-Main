package cn.iocoder.yudao.module.cms.controller.admin.content;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.media.VideoScreenshotReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import java.io.IOException;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import cn.iocoder.yudao.module.cms.service.content.media.CmsVideoService;
import ws.schild.jave.EncoderException;

@Tag(name = "管理后台 - 视频")
@RestController
@RequestMapping("/cms/video")
@Validated
@RequiredArgsConstructor
public class CmsVideoController {


    private final CmsVideoService videoService;

    private final CmsSiteService siteService;

    @Operation(summary = "视频截图")
    @PostMapping("/screenshot")
    public CommonResult<CmsResourceDO> screenshot(@RequestBody @Validated VideoScreenshotReqVO dto)
            throws EncoderException, IOException {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = this.siteService.getSite(siteId);
        CmsResourceDO cmsResource = this.videoService.videoScreenshot(site, dto.getPath(), dto.getTimestamp());
        return success(cmsResource);
    }
}