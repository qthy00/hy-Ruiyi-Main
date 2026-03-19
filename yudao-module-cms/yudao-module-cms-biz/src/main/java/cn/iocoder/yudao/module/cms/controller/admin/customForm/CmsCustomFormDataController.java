package cn.iocoder.yudao.module.cms.controller.admin.customForm;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.utils.SqlBuilder;
import cn.iocoder.yudao.module.cms.controller.admin.customForm.vo.CmsCustomFormDataPageReqVO;
import cn.iocoder.yudao.module.cms.service.model.IModelDataService;
import cn.iocoder.yudao.module.cms.service.customForm.CmsCustomFormMetaModelType;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/17 05:48
 **/
@Tag(name = "管理后台 - 自定义表单数据")
@RestController
@RequestMapping("/cms/custom-form/data")
@Validated
@RequiredArgsConstructor
public class CmsCustomFormDataController {

    private final IModelDataService modelDataService;

    @GetMapping
    @Operation(summary = "获得自定义表单数据分页")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:query')")
    public CommonResult<PageResult<?>> getCustomFormDataPage(@Valid CmsCustomFormDataPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        Page<Map<String, Object>> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize(), true);
        Consumer<SqlBuilder> consumer = sqlBuilder -> {
            sqlBuilder.and().eq(CmsCustomFormMetaModelType.FIELD_SITE_ID.getFieldName(), siteId);
            if (StrUtils.isNotEmpty(pageReqVO.getIp())) {
                sqlBuilder.and().eq(CmsCustomFormMetaModelType.FIELD_CLIENT_IP.getFieldName(), pageReqVO.getIp());
            }
        };
        IPage<Map<String, Object>> iPage = this.modelDataService.selectModelDataPage(pageReqVO.getFormId(), page, consumer);

        List<Map<String, Object>> dataList = page.getRecords().stream().map(data -> {
            Map<String, Object> map = new HashMap<>();
            data.forEach((k, v)  -> {
                if (Objects.nonNull(v) && InternalUrlUtils.isInternalUrl(v.toString())) {
                    map.put(k + "_src", InternalUrlUtils.getActualPreviewUrl(v.toString()));
                }else if(Objects.nonNull(v)){
                    map.put(k, v);
                }
            });
            return map;
        }).toList();

        return success(new PageResult<>(dataList, iPage.getTotal()));
    }

    @GetMapping("/get")
    @Operation(summary = "获得自定义表单数据详情")
    @Parameter(name = "formId", description = "表编号", required = true, example = "1024")
    @Parameter(name = "dataId", description = "数据编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:query')")
    public CommonResult<Map<String, Object>> getCustomFormData(@RequestParam("formId") Long formId,
                                                               @RequestParam("dataId") Long dataId) {
        Map<String, Object> map = this.modelDataService.getModelDataByPkValue(formId,
                Map.of(CmsCustomFormMetaModelType.FIELD_DATA_ID.getCode(), dataId));
        Map<String, Object> dataMap = new HashMap<>();
        map.forEach((k, v) -> {
            if (Objects.nonNull(v) && InternalUrlUtils.isInternalUrl(v.toString())) {
                dataMap.put(k + "_src", InternalUrlUtils.getActualPreviewUrl(v.toString()));
            }
            dataMap.put(k, v);
        });
        return success(dataMap);
    }


    @PostMapping("/{formId}")
    @Operation(summary = "创建自定义表单数据")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:create')")
    public CommonResult<Boolean> addCustomFormData(@PathVariable("formId") Long formId,
                                                @RequestBody Map<String, Object> data) {
        Long siteId = ServletUtils.getCurrentSite();
        data.put(CmsCustomFormMetaModelType.FIELD_DATA_ID.getCode(), IdUtils.getSnowflakeId());
        data.put(CmsCustomFormMetaModelType.FIELD_MODEL_ID.getCode(), formId);
        data.put(CmsCustomFormMetaModelType.FIELD_SITE_ID.getCode(), siteId);
        data.put(CmsCustomFormMetaModelType.FIELD_UUID.getCode(), StringUtils.EMPTY);
        data.put(CmsCustomFormMetaModelType.FIELD_CLIENT_IP.getCode(), "127.0.0.1");
        data.put(CmsCustomFormMetaModelType.FIELD_CREATE_TIME.getCode(), DateUtils.getDateTime());
        this.modelDataService.addModelData(formId, data);
        return success(true);
    }


    @PutMapping("/{formId}")
    @Operation(summary = "更新自定义表单数据")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:update')")
    public CommonResult<Boolean> updateCustomForm(@PathVariable("formId") Long formId,
                                                  @RequestBody Map<String, Object> data) {
        this.modelDataService.updateModelData(formId, data);
        return success(true);
    }

    @DeleteMapping("/{formId}")
    @Operation(summary = "删除自定义表单数据")
    @Parameter(name = "formId", description = "表编号", required = true, example = "1024")
    @Parameter(name = "dataIds", description = "数据编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:delete')")
    public CommonResult<Boolean> deleteCustomFormData(@PathVariable("formId") Long formId,
                                                      @RequestParam("dataIds") List<Long> dataIds) {
        List<Map<String, String>> pkValues = dataIds.stream()
                .map(id -> Map.of(CmsCustomFormMetaModelType.FIELD_DATA_ID.getCode(), id.toString())).toList();
        this.modelDataService.deleteModelDataByPkValue(formId, pkValues);
        return success(true);
    }

}
