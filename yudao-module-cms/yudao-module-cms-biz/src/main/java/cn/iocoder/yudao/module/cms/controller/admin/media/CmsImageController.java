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
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsImageDO;
import cn.iocoder.yudao.module.cms.service.media.CmsImageService;

@Tag(name = "管理后台 - 图片")
@RestController
@RequestMapping("/cms/image")
@Validated
public class CmsImageController {

    @Resource
    private CmsImageService imageService;

    @PostMapping("/create")
    @Operation(summary = "创建图片")
    @PreAuthorize("@ss.hasPermission('cms:image:create')")
    public CommonResult<Long> createImage(@Valid @RequestBody CmsImageSaveReqVO createReqVO) {
        return success(imageService.createImage(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新图片")
    @PreAuthorize("@ss.hasPermission('cms:image:update')")
    public CommonResult<Boolean> updateImage(@Valid @RequestBody CmsImageSaveReqVO updateReqVO) {
        imageService.updateImage(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除图片")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:image:delete')")
    public CommonResult<Boolean> deleteImage(@RequestParam("id") Long id) {
        imageService.deleteImage(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得图片")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:image:query')")
    public CommonResult<CmsImageRespVO> getImage(@RequestParam("id") Long id) {
        CmsImageDO image = imageService.getImage(id);
        return success(BeanUtils.toBean(image, CmsImageRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得图片分页")
    @PreAuthorize("@ss.hasPermission('cms:image:query')")
    public CommonResult<PageResult<CmsImageRespVO>> getImagePage(@Valid CmsImagePageReqVO pageReqVO) {
        PageResult<CmsImageDO> pageResult = imageService.getImagePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsImageRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出图片 Excel")
    @PreAuthorize("@ss.hasPermission('cms:image:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportImageExcel(@Valid CmsImagePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsImageDO> list = imageService.getImagePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "图片.xls", "数据", CmsImageRespVO.class,
                        BeanUtils.toBean(list, CmsImageRespVO.class));
    }

}