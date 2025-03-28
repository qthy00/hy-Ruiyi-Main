package cn.iocoder.yudao.module.cms.controller.admin.media;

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
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsAudioDO;
import cn.iocoder.yudao.module.cms.service.media.CmsAudioService;

@Tag(name = "管理后台 - 音频")
@RestController
@RequestMapping("/cms/audio")
@Validated
public class CmsAudioController {

    @Resource
    private CmsAudioService audioService;

    @PostMapping("/create")
    @Operation(summary = "创建音频")
    @PreAuthorize("@ss.hasPermission('cms:audio:create')")
    public CommonResult<Long> createAudio(@Valid @RequestBody CmsAudioSaveReqVO createReqVO) {
        return success(audioService.createAudio(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新音频")
    @PreAuthorize("@ss.hasPermission('cms:audio:update')")
    public CommonResult<Boolean> updateAudio(@Valid @RequestBody CmsAudioSaveReqVO updateReqVO) {
        audioService.updateAudio(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除音频")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:audio:delete')")
    public CommonResult<Boolean> deleteAudio(@RequestParam("id") Long id) {
        audioService.deleteAudio(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得音频")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:audio:query')")
    public CommonResult<CmsAudioRespVO> getAudio(@RequestParam("id") Long id) {
        CmsAudioDO audio = audioService.getAudio(id);
        return success(BeanUtils.toBean(audio, CmsAudioRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得音频分页")
    @PreAuthorize("@ss.hasPermission('cms:audio:query')")
    public CommonResult<PageResult<CmsAudioRespVO>> getAudioPage(@Valid CmsAudioPageReqVO pageReqVO) {
        PageResult<CmsAudioDO> pageResult = audioService.getAudioPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsAudioRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出音频 Excel")
    @PreAuthorize("@ss.hasPermission('cms:audio:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportAudioExcel(@Valid CmsAudioPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsAudioDO> list = audioService.getAudioPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "音频.xls", "数据", CmsAudioRespVO.class,
                        BeanUtils.toBean(list, CmsAudioRespVO.class));
    }

}