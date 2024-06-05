package cn.iocoder.yudao.module.cms.controller.admin.columnManager;

import cn.iocoder.yudao.framework.common.core.KeyValue;
import cn.iocoder.yudao.framework.excel.core.enums.ExcelColumn;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsTagDO;
import cn.iocoder.yudao.module.cms.service.columnManager.CmsTagService;
import cn.iocoder.yudao.module.cms.utils.ModelUtils;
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
        ColumnManagerRespVO columnManager = columnManagerService.getColumnManager(reqVO.getId(), reqVO.getSiteId());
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
    public CommonResult<ColumnManagerRespVO> getColumnManager(@RequestParam("id") Long id, @RequestParam("siteId") Long siteId) {
        ColumnManagerRespVO respVO = columnManagerService.getColumnManager(id, siteId);
        return success(respVO);
    }

    //@GetMapping("/getTags")
    //@Operation(summary = "获得栏目管理")
    //@Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    //public CommonResult<List<CmsTagRespVO>> getTags(@RequestParam("id") Long id) {
    //    List<CmsTagDO> respVO = columnManagerService.getTags(id);
    //    return success(BeanUtils.toBean(respVO, CmsTagRespVO.class));
    //}

    @GetMapping("/getTagList")
    @Operation(summary = "获得栏目信息及标签列表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @Parameter(name = "siteId", description = "所属站点ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<CmsColumnTagRespVO> getColumnTagList(@RequestParam("id") Long id, @RequestParam("siteId") Long siteId) {
        CmsColumnTagRespVO respVO = columnManagerService.getColumnTagList(id, siteId);
        return success(respVO);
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
                CmsColumnImportExcelVO.builder().index(1).name("资讯").parentName("").aliasName("资讯").classPageKey("最新资讯")
                        .introduction("你想要的最新资讯都在这里").classUrl("/news").myOrder(0).isLast(false).isChecked(false)
                        .isOpenComment(true).isOpenContribute(true).build(),
                CmsColumnImportExcelVO.builder().index(2).name("游戏列表").parentName("").aliasName("游戏").classPageKey("游戏列表")
                        .introduction("XXXXXXXXXXXXX").classUrl("/games").myOrder(0).isLast(false).isChecked(false)
                        .isOpenComment(true).isOpenContribute(true).build(),
                CmsColumnImportExcelVO.builder().index(3).name("手游").parentName("游戏列表").aliasName("手游").classPageKey("手机游戏")
                        .introduction("XXXXXXXXXXXXX").classUrl("/phone-game").myOrder(0).isLast(false).isChecked(false)
                        .isOpenComment(true).isOpenContribute(true).build(),
                CmsColumnImportExcelVO.builder().index(4).name("安卓").parentName("游戏列表#手游").aliasName("安卓").classPageKey("安卓游戏")
                        .introduction("XXXXXXXXXXXXX").classUrl("/android").myOrder(0).isLast(true).isChecked(false)
                        .isOpenComment(true).isOpenContribute(true).build()
        );
        // 输出
        ExcelUtils.write(response, "栏目导入模板.xls", "栏目列表", CmsColumnImportExcelVO.class, list, builderSelectMap());
    }

    private List<KeyValue<ExcelColumn, List<String>>> builderSelectMap() {
        List<KeyValue<ExcelColumn, List<String>>> selectMap = new ArrayList<>();
        // 字典数据类型
        List<String> booleanStrings  = dictDataApi.getDictDataLabelList(BOOLEAN_STRING);
        //获取数据表信息
        List<String> modelNames = ModelUtils.getInstance().getModelNames();
        // 添加到 selectMap 中
        selectMap.add(new KeyValue<>(ExcelColumn.F, modelNames));
        selectMap.add(new KeyValue<>(ExcelColumn.J, booleanStrings )); // 是否为终极栏目
        selectMap.add(new KeyValue<>(ExcelColumn.K, booleanStrings )); // 是否需要审核
        selectMap.add(new KeyValue<>(ExcelColumn.L, booleanStrings )); // 是否开启评论
        selectMap.add(new KeyValue<>(ExcelColumn.M, booleanStrings )); // 是否开放投稿
        return selectMap;
    }

    @PostMapping("/import")
    @Operation(summary = "导入栏目")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:import')")
    public CommonResult<CmsColumnImportRespVO> importExcel(@Valid CmsColumnImportReqVO importReqVO) throws Exception {
        List<CmsColumnImportExcelVO> list = ExcelUtils.read(importReqVO.getFile(), CmsColumnImportExcelVO.class);
        return success(columnManagerService.importColumnList(list, importReqVO));
    }



}