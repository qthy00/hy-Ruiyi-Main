package cn.iocoder.yudao.module.cms.controller.admin.model;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import cn.iocoder.yudao.module.cms.service.model.IModelDataService;
import cn.iocoder.yudao.module.cms.service.model.impl.CmsExtendMetaModelType;
import cn.iocoder.yudao.module.cms.service.property.impl.ContentTypesProperty;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import io.swagger.v3.oas.annotations.Parameters;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.opc.ContentTypes;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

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

import cn.iocoder.yudao.module.cms.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import cn.iocoder.yudao.module.cms.service.model.CmsModelService;

@Tag(name = "管理后台 - 元数据模型")
@RestController
@RequestMapping("/cms/model")
@Validated
@RequiredArgsConstructor
public class CmsModelController {

    private final CmsSiteService siteService;

    private final IModelDataService modelDataService;

    private final CmsModelService modelService;

    private final List<IMetaControlType> controlTypes;

    @GetMapping("/controls")
    @Operation(summary = "元数据字段控件列表")
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    public CommonResult<List<Map<String, String>>> getControlTypeOptions() {
        List<Map<String, String>> list = controlTypes.stream().map(t ->
                Map.of("id", t.getType(), "name", t.getName())
        ).toList();
        return success(list);
    }

    @GetMapping("/tables")
    @Operation(summary = "获得模型数据表")
    @Parameter(name = "type", description = "类型", required = true)
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    public CommonResult<List<String>> getModel(@RequestParam("type") String type) {
        List<String> list = modelService.listModelDataTables(type);
        return success(list);
    }

    @GetMapping("/table-fields")
    @Operation(summary = "查询扩展模型数据保存表字段")
    @Parameter(name = "modelId", description = "模型ID", required = true)
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    public CommonResult<List<String>> getModelTableFields(@RequestParam("modelId") Long modelId) {
        CmsModelRespVO model = modelService.getCmsModel(modelId);
        List<String> list = modelService.listModelTableFields(model);
        return success(list);
    }


    @PostMapping("/create")
    @Operation(summary = "创建内容模型")
    @PreAuthorize("@ss.hasPermission('cms:model:create')")
    public CommonResult<Long> createModel(@Valid @RequestBody CmsModelSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        return success(modelService.createModel(createReqVO, siteId));
    }

    @PostMapping("/copy")
    @Operation(summary = "复制内容模型")
    @PreAuthorize("@ss.hasPermission('cms:model:create')")
    public CommonResult<Long> copyModel(@Valid @RequestBody CmsModelSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        return success(modelService.copyModel(createReqVO, siteId));
    }

    @PutMapping("/update")
    @Operation(summary = "更新内容模型")
    @PreAuthorize("@ss.hasPermission('cms:model:update')")
    public CommonResult<Boolean> updateModel(@Valid @RequestBody CmsModelSaveReqVO updateReqVO) {
        modelService.updateModel(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除内容模型")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:model:delete')")
    public CommonResult<Boolean> deleteModel(@RequestParam("id") Long id) {
        modelService.deleteModel(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得内容模型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    public CommonResult<CmsModelRespVO> getModel(@RequestParam("id") Long id) {
        return success(modelService.getCmsModel(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得内容模型分页")
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    public CommonResult<PageResult<CmsModelRespVO>> getModelPage(@Valid CmsModelPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setOwnerId(siteId);
        PageResult<CmsModelDO> pageResult = modelService.getModelPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsModelRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出内容模型 Excel")
    @PreAuthorize("@ss.hasPermission('cms:model:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportModelExcel(@Valid CmsModelPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsModelDO> list = modelService.getModelPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "内容模型.xls", "数据", CmsModelRespVO.class,
                        BeanUtils.toBean(list, CmsModelRespVO.class));
    }

    @GetMapping("/options")
    @Operation(summary = "获得模型选项")
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    @Parameter(name = "types", description = "类型", required = false)
    public CommonResult<List<CmsModelRespVO>> getModelOptions(@RequestParam(value = "types", required = false ) List<String> types) {
        Long siteId = ServletUtils.getCurrentSite();
        if(types == null || types.isEmpty()) {
            CmsSiteDO site = siteService.getSite(siteId);
            String[] propValue = ContentTypesProperty.getValue(site.getConfigProps());
            types =  propValue.length > 0 ? Arrays.asList(propValue) : null;
        }
        CmsModelPageReqVO reqVO = new CmsModelPageReqVO()
                .setContentType(types)
                .setOwnerId(siteId)
                .setOwnerType(CmsExtendMetaModelType.TYPE);
        List<CmsModelDO> list = modelService.getModelOptions(reqVO);
        return success(BeanUtils.toBean(list, CmsModelRespVO.class));
    }

    @GetMapping("/data")
    @Operation(summary = "获得模型数据")
    @Parameters({
            @Parameter(name = "modelId", description = "模型编号", required = true, example = "1024"),
            @Parameter(name = "dataType", description = "数据类型", required = true, example = "site"),
            @Parameter(name = "dataId", description = "数据编号", required = false, example = "1024"),
    })
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    public CommonResult<List<CmsModelDataRespVO>> getModel(@RequestParam("modelId") Long modelId,
                                                 @RequestParam("dataType") String dataType,
                                                 @RequestParam(value = "dataId", required = false) Long dataId) {
        return success(modelDataService.getModelData(modelId, dataType, dataId));
    }


}