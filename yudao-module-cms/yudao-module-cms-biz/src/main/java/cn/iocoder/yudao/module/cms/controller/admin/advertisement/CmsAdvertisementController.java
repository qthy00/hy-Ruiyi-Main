package cn.iocoder.yudao.module.cms.controller.admin.advertisement;

import cn.iocoder.yudao.module.cms.service.advertisement.IAdvertisementType;
import io.swagger.v3.oas.annotations.Parameters;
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

import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsAdvertisementService;

@Tag(name = "管理后台 - 广告")
@RestController
@RequestMapping("/cms/advertisement")
@Validated
public class CmsAdvertisementController {

    @Resource
    private CmsAdvertisementService advertisementService;

    @GetMapping("/types")
    @Operation(summary = "获得广告类型列表")
    @PreAuthorize("@ss.hasPermission('cms:advertisement:query')")
    public CommonResult<List<Map<String, String>>> getAdvertisementsTypes() {
        List<Map<String, String>> list= advertisementService.getAdvertisementTypeList()
                .stream()
                .map(t -> Map.of("id", t.getId(), "name", t.getName()))
                .toList();
        return success(list);
    }


    @PostMapping("/create")
    @Operation(summary = "创建广告")
    @PreAuthorize("@ss.hasPermission('cms:advertisement:create')")
    public CommonResult<Long> createAdvertisement(@Valid @RequestBody CmsAdvertisementSaveReqVO createReqVO) {
        return success(advertisementService.createAdvertisement(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新广告")
    @PreAuthorize("@ss.hasPermission('cms:advertisement:update')")
    public CommonResult<Boolean> updateAdvertisement(@Valid @RequestBody CmsAdvertisementSaveReqVO updateReqVO) {
        advertisementService.updateAdvertisement(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新广告状态")
    @Parameters({
            @Parameter(name = "id", description = "编号", required = true),
            @Parameter(name = "status", description = "状态", required = true)
    })
    public CommonResult<Boolean> updateAdvertisementStatus(@RequestParam("id") Long id,
                                                            @RequestParam("status") Integer status) {
        advertisementService.updateAdvertisementStatus(id, status);
        return success(true);
    }


    @DeleteMapping("/delete")
    @Operation(summary = "删除广告")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:advertisement:delete')")
    public CommonResult<Boolean> deleteAdvertisement(@RequestParam("id") Long id) {
        advertisementService.deleteAdvertisement(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得广告")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:advertisement:query')")
    public CommonResult<CmsAdvertisementRespVO> getAdvertisement(@RequestParam("id") Long id) {
        CmsAdvertisementDO advertisement = advertisementService.getAdvertisement(id);
        CmsAdvertisementRespVO respVO = BeanUtils.toBean(advertisement, CmsAdvertisementRespVO.class);
        respVO.dealPreviewResourcePath();
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得广告分页")
    @PreAuthorize("@ss.hasPermission('cms:advertisement:query')")
    public CommonResult<PageResult<CmsAdvertisementRespVO>> getAdvertisementPage(@Valid CmsAdvertisementPageReqVO pageReqVO) {
        PageResult<CmsAdvertisementDO> pageResult = advertisementService.getAdvertisementPage(pageReqVO);
        PageResult<CmsAdvertisementRespVO> result = BeanUtils.toBean(pageResult, CmsAdvertisementRespVO.class);
        result.getList().forEach(adv -> {
            IAdvertisementType advertisementType = advertisementService.getAdvertisementType(adv.getType());
            if (Objects.nonNull(advertisementType)) {
                adv.setTypeName(advertisementType.getName());
            }
        });
        return success(result);
    }

}