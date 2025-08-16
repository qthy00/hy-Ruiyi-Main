package cn.iocoder.yudao.module.cms.controller.admin.model;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.cms.controller.admin.model.vo.CmsModelFieldPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.model.vo.CmsModelFieldRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.model.vo.CmsModelFieldSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelFieldDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModel;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModelField;
import cn.iocoder.yudao.module.cms.service.model.CmsModelFieldService;
import cn.iocoder.yudao.module.cms.service.model.CmsModelService;
import cn.iocoder.yudao.module.cms.utils.ModelUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 内容模型字段")
@RestController
@RequestMapping("/cms/model-field")
@Validated
public class CmsModelFieldController {

    @Resource
    private CmsModelService modelService;

    @Resource
    private CmsModelFieldService modelFieldService;

    @PostMapping("/create")
    @Operation(summary = "创建内容模型字段")
    @PreAuthorize("@ss.hasPermission('cms:model:create')")
    public CommonResult<Long> createModelField(@Valid @RequestBody CmsModelFieldSaveReqVO createReqVO) {
        return success(modelFieldService.createModelField(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新内容模型字段")
    @PreAuthorize("@ss.hasPermission('cms:model:update')")
    public CommonResult<Boolean> updateModelField(@Valid @RequestBody CmsModelFieldSaveReqVO updateReqVO) {
        modelFieldService.updateModelField(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除内容模型字段")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:model:delete')")
    public CommonResult<Boolean> deleteModelField(@RequestParam("id") Long id) {
        modelFieldService.deleteModelField(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得内容模型字段")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    public CommonResult<CmsModelFieldRespVO> getModelField(@RequestParam("id") Long id) {
        CmsModelFieldDO modelField = modelFieldService.getModelField(id);
        return success(BeanUtils.toBean(modelField, CmsModelFieldRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得内容模型字段分页")
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    public CommonResult<PageResult<CmsModelFieldRespVO>> getModelFieldPage(@Valid CmsModelFieldPageReqVO pageReqVO) {
        PageResult<CmsModelFieldDO> pageResult = modelFieldService.getModelFieldPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsModelFieldRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出内容模型字段 Excel")
    @PreAuthorize("@ss.hasPermission('cms:model:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportModelFieldExcel(@Valid CmsModelFieldPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsModelFieldDO> list = modelFieldService.getModelFieldPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "内容模型字段.xls", "数据", CmsModelFieldRespVO.class,
                        BeanUtils.toBean(list, CmsModelFieldRespVO.class));
    }


    @GetMapping("/all")
    @Operation(summary = "获得所有模型字段")
    @PreAuthorize("@ss.hasPermission('cms:model:query')")
    public CommonResult<List<MetaModelField>> listAllModelFields(@RequestParam Long modelId,
                                                                 @RequestParam(required = false, defaultValue = "true") Boolean ignoreFixedField) {
        MetaModel model = this.modelService.getMetaModel(modelId);
        List<MetaModelField> fields = new ArrayList<>(model.getFields());
        if (!ignoreFixedField) {
            fields.addAll(ModelUtils.getMetaModelType(model.getModel().getOwnerType()).getFixedFields());
        }
        return success(fields);
    }


}