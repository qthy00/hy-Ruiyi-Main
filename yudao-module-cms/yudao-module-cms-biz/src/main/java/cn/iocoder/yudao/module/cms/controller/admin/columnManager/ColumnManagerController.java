package cn.iocoder.yudao.module.cms.controller.admin.columnManager;

import cn.iocoder.yudao.framework.common.core.KeyValue;
import cn.iocoder.yudao.framework.excel.core.enums.ExcelColumn;
import cn.iocoder.yudao.framework.ip.core.Area;
import cn.iocoder.yudao.framework.ip.core.utils.AreaUtils;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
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
import java.util.stream.Collectors;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.cms.enums.DictTypeConstants.*;

import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.ColumnManagerDO;
import cn.iocoder.yudao.module.cms.service.columnManager.ColumnManagerService;

/**
 * @author 好游-叶福东
 * @date 2024年04月16日 16:27
 *
 *  代码说明：
 *      1.控制层
 *      2.
 */


@Tag(name = "管理后台 - 栏目管理")
@RestController
@RequestMapping("/cms/column-manager")
@Validated
public class ColumnManagerController {

    @Resource
    private ColumnManagerService columnManagerService;

    @Resource
    private DictDataApi dictDataApi;

    @PostMapping("/create")
    @Operation(summary = "创建栏目管理")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:create')")
    public CommonResult<Long> createColumnManager(@Valid @RequestBody ColumnManagerSaveReqVO createReqVO) {
        return success(columnManagerService.createColumnManager(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新栏目管理")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:update')")
    public CommonResult<Boolean> updateColumnManager(@Valid @RequestBody ColumnManagerSaveReqVO updateReqVO) {
        columnManagerService.updateColumnManager(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "修改栏目状态")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:update')")
    public CommonResult<Boolean> updateColumnStatus(@Valid @RequestBody CmsColumnUpdateStatusReqVO reqVO) {
        columnManagerService.updateColumnStatus(reqVO.getId(), reqVO.getStatus());
        ColumnManagerDO columnManager = columnManagerService.getColumnManager(reqVO.getId());
        String sonList = columnManager.getSonList();
        if(sonList != null){
            List<Long> sonIdList = columnManagerService.extractIdsFromString(sonList);
            for (Long sonId : sonIdList) {
                columnManagerService.updateColumnStatus(sonId, reqVO.getStatus());
            }
        }
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除栏目管理")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:column-manager:delete')")
    public CommonResult<Boolean> deleteColumnManager(@RequestParam("id") Long id) {
        columnManagerService.deleteColumnManager(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得栏目管理")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<ColumnManagerRespVO> getColumnManager(@RequestParam("id") Long id) {
        ColumnManagerDO columnManager = columnManagerService.getColumnManager(id);
        return success(BeanUtils.toBean(columnManager, ColumnManagerRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得栏目列表")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<List<ColumnManagerRespVO>> getColumnManagerList(@Valid ColumnManagerListReqVO listReqVO) {
        List<ColumnManagerDO> list = columnManagerService.getColumnManagerList(listReqVO);
        return success(BeanUtils.toBean(list, ColumnManagerRespVO.class));
    }

    @GetMapping(value = "/simple-list")
    @Operation(summary = "获取栏目精简信息列表", description = "只包含精简信息，主要用于前端的下拉选项")
    public CommonResult<List<CmsColumnSimpleRespVO>> getCustomerSimpleList(Long siteId, String type) {
        ColumnManagerListReqVO reqVO = new ColumnManagerListReqVO();
        reqVO.setSiteId(siteId);
        if("used".equals(type)){
            reqVO.setIsLast(false);
        }
        reqVO.setStatus(0);
        List<ColumnManagerDO> list = columnManagerService.getColumnManagerList(reqVO);
        // 只返回 id、name 等精简字段
        return success(BeanUtils.toBean(list, CmsColumnSimpleRespVO.class));

    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出栏目管理 Excel")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportColumnManagerExcel(@Valid ColumnManagerListReqVO listReqVO,
              HttpServletResponse response) throws IOException {
        List<ColumnManagerDO> list = columnManagerService.getColumnManagerList(listReqVO);
        // 导出 Excel
        ExcelUtils.write(response, "栏目管理.xls", "数据", ColumnManagerRespVO.class,
                        BeanUtils.toBean(list, ColumnManagerRespVO.class));
    }

    @GetMapping("/get-import-template")
    @Operation(summary = "获得导入栏目模板")
    public void importTemplate(HttpServletResponse response) throws IOException {
        // 手动创建导出 demo
        List<CmsColumnImportExcelVO> list = Arrays.asList(
                CmsColumnImportExcelVO.builder().name("资讯").parentName("好游科技").aliasName("资讯").classPageKey("最新资讯")
                        .introduction("你想要的最新资讯都在这里").classUrl("news").myOrder(1).isLast(false).isChecked(false)
                        .isOpenComment(true).isOpenContribute(true).build(),
                CmsColumnImportExcelVO.builder().name("产品列表").parentName("好游科技").aliasName("产品").classPageKey("产品展示")
                        .introduction("XXXXXXXXXXXXX").classUrl("product").myOrder(2).isLast(false).isChecked(false)
                        .isOpenComment(true).isOpenContribute(true).build()
        );
        // 输出
        ExcelUtils.write(response, "栏目导入模板.xls", "栏目列表", CmsColumnImportExcelVO.class, list, builderSelectMap());
    }

    private List<KeyValue<ExcelColumn, List<String>>> builderSelectMap() {
        List<KeyValue<ExcelColumn, List<String>>> selectMap = new ArrayList<>();
        // TODO 获取栏目下拉数据

        // 获取是否为终极栏目
        List<String> columnLast = dictDataApi.getDictDataLabelList(BOOLEAN_STRING);
        selectMap.add(new KeyValue<>(ExcelColumn.H, columnLast));
        // 获取是否需要审核
        List<String> columnChecked = dictDataApi.getDictDataLabelList(BOOLEAN_STRING);
        selectMap.add(new KeyValue<>(ExcelColumn.I, columnChecked));
        // 获取是否开启评论
        List<String> columnOpenComment = dictDataApi.getDictDataLabelList(BOOLEAN_STRING);
        selectMap.add(new KeyValue<>(ExcelColumn.J, columnOpenComment));
        // 是否是否开放投稿
        List<String> columnOpenContribute = dictDataApi.getDictDataLabelList(BOOLEAN_STRING);
        selectMap.add(new KeyValue<>(ExcelColumn.K, columnOpenContribute));
        return selectMap;
    }



}