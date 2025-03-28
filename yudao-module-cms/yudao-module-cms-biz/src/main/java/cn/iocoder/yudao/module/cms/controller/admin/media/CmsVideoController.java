package cn.iocoder.yudao.module.cms.controller.admin.media;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.media.VideoScreenshotReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsVideoDO;
import cn.iocoder.yudao.module.cms.service.media.CmsVideoService;
import ws.schild.jave.EncoderException;

@Tag(name = "管理后台 - 视频")
@RestController
@RequestMapping("/cms/video")
@Validated
@RequiredArgsConstructor
public class CmsVideoController {


    private final CmsVideoService videoService;

    private final CmsSiteService siteService;

    @PostMapping("/create")
    @Operation(summary = "创建视频")
    @PreAuthorize("@ss.hasPermission('cms:video:create')")
    public CommonResult<Long> createVideo(@Valid @RequestBody CmsVideoSaveReqVO createReqVO) {
        return success(videoService.createVideo(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新视频")
    @PreAuthorize("@ss.hasPermission('cms:video:update')")
    public CommonResult<Boolean> updateVideo(@Valid @RequestBody CmsVideoSaveReqVO updateReqVO) {
        videoService.updateVideo(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除视频")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:video:delete')")
    public CommonResult<Boolean> deleteVideo(@RequestParam("id") Long id) {
        videoService.deleteVideo(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得视频")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:video:query')")
    public CommonResult<CmsVideoRespVO> getVideo(@RequestParam("id") Long id) {
        CmsVideoDO video = videoService.getVideo(id);
        return success(BeanUtils.toBean(video, CmsVideoRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得视频分页")
    @PreAuthorize("@ss.hasPermission('cms:video:query')")
    public CommonResult<PageResult<CmsVideoRespVO>> getVideoPage(@Valid CmsVideoPageReqVO pageReqVO) {
        PageResult<CmsVideoDO> pageResult = videoService.getVideoPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsVideoRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出视频 Excel")
    @PreAuthorize("@ss.hasPermission('cms:video:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportVideoExcel(@Valid CmsVideoPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsVideoDO> list = videoService.getVideoPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "视频.xls", "数据", CmsVideoRespVO.class,
                        BeanUtils.toBean(list, CmsVideoRespVO.class));
    }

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