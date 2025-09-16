package cn.iocoder.yudao.module.cms.controller.admin.column;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.ChineseSpelling;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.*;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.column.ICatalogType;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Link;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Catalog;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.service.property.impl.ContentTypesProperty;
import cn.iocoder.yudao.module.cms.service.publish.CmsPublishService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.product.api.spu.dto.ProductSpuPageRespVO;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * @author Lilia
 * @date 2024年04月16日 16:27
 */


@Tag(name = "管理后台 - 栏目管理")
@RestController
@RequestMapping("/cms/category")
@Validated
@RequiredArgsConstructor
public class CmsColumnController {


    private final CmsColumnService cmsColumnService;

    private final CmsSiteService siteService;

    private final List<ICatalogType> catalogTypes;

    private final CmsPublishService publishService;

    private final CmsPublishPipeService publishPipeService;

    private final AsyncTaskManager asyncTaskManager;

    private final AdminUserApi adminUserApi;


    @GetMapping("/types")
    @Operation(summary = "获得栏目类型数据")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<List<Map<String, String>>> getCatalogTypes() {
        List<Map<String, String>> list = this.catalogTypes.stream()
                .map(t -> Map.of("id", t.getId(), "name", t.getName()))
                .toList();
        return success(list);
    }

    @GetMapping("/spu-page")
    @Operation(summary = "获得栏目信息及标签列表")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<PageResult<ProductSpuPageRespVO>> getSpuPage(@Valid CmsCateSpuReqVO pageReqVO) {
        return success(cmsColumnService.getSpuPage(pageReqVO));
    }

    @PutMapping("/add-spu")
    @Operation(summary = "向栏目下添加商品")
    public CommonResult<Boolean> addGoods(@Valid @RequestBody CmsCateAddGoodsReqVO ReqVO) {
        return success(cmsColumnService.addGoods(ReqVO));
    }

    @PutMapping("/remove-spu")
    @Operation(summary = "移除栏目下商品")
    public CommonResult<Boolean> removeGoods(@Valid @RequestBody CmsCateAddGoodsReqVO ReqVO) {
        return success(cmsColumnService.removeGoods(ReqVO));
    }

    @PostMapping("/create")
    @Operation(summary = "创建栏目")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:create')")
    public CommonResult<Long> createColumnManager(@Valid @RequestBody CmsColumnSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(cmsColumnService.createColumnManager(createReqVO));
    }

    @PostMapping("/create-batch")
    @Operation(summary = "创建栏目")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:create')")
    public CommonResult<Boolean> createColumnManagerBatch(@Valid @RequestBody CmsColumnBatchSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        cmsColumnService.batchAddCatalog(createReqVO);
        return success(true);
    }

    @PutMapping("/update")
    @Operation(summary = "更新栏目")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:update')")
    public CommonResult<Boolean> updateColumnManager(@Valid @RequestBody CmsColumnUpdateReqVO updateReqVO) {
        cmsColumnService.updateColumnManager(updateReqVO);
        return success(true);
    }


    @DeleteMapping("/delete")
    @Operation(summary = "删除栏目管理")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:column-manager:delete')")
    public CommonResult<String> deleteColumnManager(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        AsyncTask task = new AsyncTask("DeleteCatalog-" + id) {

            @Override
            public void run0() {
                cmsColumnService.deleteColumnManager(id, userId);
            }
        };
        this.asyncTaskManager.execute(task);
        return success(task.getTaskId());
    }

    @GetMapping("/get")
    @Operation(summary = "查询栏目详情数据")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<CmsColumnRespVO> getColumnManager(@RequestParam("id") Long id) {
        CmsColumnDO catalog = cmsColumnService.getCatalog(id);
        CmsColumnRespVO respVO = BeanUtils.toBean(catalog, CmsColumnRespVO.class);
        if (StrUtils.isNotEmpty(respVO.getLogo())) {
            respVO.setLogoSrc(InternalUrlUtils.getActualPreviewUrl(respVO.getLogo()));
        }
        List<CmsPublishPipePropVO> publishPipeProps = publishPipeService.getPublishPipeProps(catalog.getSiteId(),
                CmsPublishPipeProp.PublishPipePropUseType.Catalog, catalog.getPublishPipeProps());
        respVO.setPublishPipeData(publishPipeProps);
        return success(respVO);
    }

    @GetMapping("/publishPipeProps")
    @Operation(summary = "查询栏目发布通道属性")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<List<CmsPublishPipePropVO>> getPublishPipeProps() {
        Long siteId = ServletUtils.getCurrentSite();

        List<CmsPublishPipePropVO> publishPipeProps = publishPipeService.getPublishPipePropsInfo(siteId,
                CmsPublishPipeProp.PublishPipePropUseType.Catalog);

        return success(publishPipeProps);
    }

    @GetMapping("/subjectInfo")
    @Operation(summary = "获得栏目信息及科目列表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<CmsColumnSubjectTreeVO> getSubjectInfo(@RequestParam("id") Long id) {
        CmsColumnSubjectTreeVO respVO = cmsColumnService.getSubjectInfo(id);
        return success(respVO);
    }

    @GetMapping("/getTagList")
    @Operation(summary = "获得栏目信息及科目列表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<CmsColumnTagRespVO> getColumnTagList(@RequestParam("id") Long id) {
        Long siteId = ServletUtils.getCurrentSite();
        CmsColumnTagRespVO respVO = cmsColumnService.getColumnTagList(id, siteId);
        return success(respVO);
    }

    @GetMapping("/list")
    @Operation(summary = "获得栏目列表")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<List<CmsColumnRespVO>> getColumnManagerList(@Valid CmsColumnListReqVO listReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        listReqVO.setSiteId(siteId);
        List<CmsColumnDO> list = cmsColumnService.getColumnManagerList(listReqVO);
        return success(BeanUtils.toBean(list, CmsColumnRespVO.class));
    }

    @GetMapping(value = "/simple-list")
    @Operation(summary = "获取栏目精简信息列表", description = "只包含精简信息，主要用于前端的下拉选项")
    @Parameters({
            @Parameter(name = "type", description = "栏目类型", required = true),
            @Parameter(name = "siteId", description = "站点ID", required = false),
            @Parameter(name = "disableLink", description = "是否禁用", required = false)
    })
    public CommonResult<List<CmsColumnSimpleRespVO>> getCustomerSimpleList(@RequestParam("type") String type,
                                                                           @RequestParam(value = "siteId", required = false) Long siteId,
                                                                           @RequestParam(value = "disableLink", required = false) Boolean disableLink) {
        if(!IdUtils.validate(siteId)){
            siteId = ServletUtils.getCurrentSite();
        }

        CmsSiteDO site = siteService.getSite(siteId);
        CmsColumnListReqVO reqVO = new CmsColumnListReqVO();
        reqVO.setSiteId(siteId);
        if ("used".equals(type)) {
            reqVO.setIsLast(false);
        } else if ("show".equals(type)) {
            reqVO.setVisibleFlag(true);
        }

        List<CmsColumnDO> list = cmsColumnService.getColumnManagerList(reqVO);
        list.forEach(item -> {
            String internalUrl = InternalUrlUtils.getInternalUrl(InternalDataType_Catalog.ID, item.getId());
            item.setInternalUrl(internalUrl);
            if (disableLink != null && disableLink) {
                item.setDisabled(CatalogType_Link.ID.equals(item.getCatalogType()));
            }
            String[] value = ContentTypesProperty.getValue(item.getConfigProps());
            if (value == null || value.length == 0) {
                value = ContentTypesProperty.getValue(site.getConfigProps());
            }
            item.setContentType(value);
        });
        List<CmsColumnSimpleRespVO> respVO = BeanUtils.toBean(list, CmsColumnSimpleRespVO.class);
        // 只返回 id、name 等精简字段
        return success(respVO);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出栏目管理 Excel")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportColumnManagerExcel(@Valid CmsColumnListReqVO listReqVO,
                                         HttpServletResponse response) throws IOException {
        List<CmsColumnDO> list = cmsColumnService.getColumnManagerList(listReqVO);
        // 导出 Excel
        ExcelUtils.write(response, "栏目管理.xls", "数据", CmsColumnRespVO.class,
                BeanUtils.toBean(list, CmsColumnRespVO.class));
    }

    @GetMapping("/get-import-template")
    @Operation(summary = "获得导入栏目模板")
    public void importTemplate(HttpServletResponse response) throws IOException {
        // 手动创建导出 demo
        List<CmsColumnImportExcelVO> list = Arrays.asList(
                CmsColumnImportExcelVO.builder().index(1).name("资讯").parentName("").aliasName("资讯").seoKeywords("最新资讯")
                        .seoDescription("你想要的最新资讯都在这里").classUrl("/news").myOrder(0L).isLast(false).isChecked(false)
                        .isOpenComment(true).isOpenContribute(true).build(),
                CmsColumnImportExcelVO.builder().index(2).name("游戏列表").parentName("").aliasName("游戏").seoKeywords("游戏列表")
                        .seoDescription("XXXXXXXXXXXXX").classUrl("/games").myOrder(0L).isLast(false).isChecked(false)
                        .isOpenComment(true).isOpenContribute(true).build(),
                CmsColumnImportExcelVO.builder().index(3).name("手游").parentName("游戏列表").aliasName("手游").seoKeywords("手机游戏")
                        .seoDescription("XXXXXXXXXXXXX").classUrl("/phone-game").myOrder(0L).isLast(false).isChecked(false)
                        .isOpenComment(true).isOpenContribute(true).build(),
                CmsColumnImportExcelVO.builder().index(4).name("安卓").parentName("游戏列表#手游").aliasName("安卓").seoKeywords("安卓游戏")
                        .seoDescription("XXXXXXXXXXXXX").classUrl("/android").myOrder(0L).isLast(true).isChecked(false)
                        .isOpenComment(true).isOpenContribute(true).build()
        );
        // 输出
        ExcelUtils.write(response, "栏目导入模板.xls", "栏目列表", CmsColumnImportExcelVO.class, list);
    }

    //private List<KeyValue<ExcelColumn, List<String>>> builderSelectMap() {
    //    List<KeyValue<ExcelColumn, List<String>>> selectMap = new ArrayList<>();
    //    // 字典数据类型
    //    List<String> booleanStrings  = dictDataApi.getDictDataLabelList(BOOLEAN_STRING);
    //    //获取数据表信息
    //    List<String> modelNames = ModelUtils.getInstance().getModelNames();
    //    // 添加到 selectMap 中
    //    selectMap.add(new KeyValue<>(ExcelColumn.F, modelNames));
    //    selectMap.add(new KeyValue<>(ExcelColumn.J, booleanStrings )); // 是否为终极栏目
    //    selectMap.add(new KeyValue<>(ExcelColumn.K, booleanStrings )); // 是否需要审核
    //    selectMap.add(new KeyValue<>(ExcelColumn.L, booleanStrings )); // 是否开启评论
    //    selectMap.add(new KeyValue<>(ExcelColumn.M, booleanStrings )); // 是否开放投稿
    //    return selectMap;
    //}

    @PostMapping("/import")
    @Operation(summary = "导入栏目")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:import')")
    public CommonResult<CmsColumnImportRespVO> importExcel(@Valid CmsColumnImportReqVO importReqVO) throws Exception {
        List<CmsColumnImportExcelVO> list = ExcelUtils.read(importReqVO.getFile(), CmsColumnImportExcelVO.class);
        return success(cmsColumnService.importColumnList(list, importReqVO));
    }


    @GetMapping("/lastId")
    @Operation(summary = "获得栏目最新ID")
    @Parameter(name = "siteId", description = "站点编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<Long> getLastId(@RequestParam("siteId") Long siteId) {
        return success(cmsColumnService.getLastId(siteId));
    }


    @PostMapping("/spelling")
    @Operation(summary = "中文字转首字母")
    public CommonResult<Map<String, String>> getChineseCapitalizedSpellingForAliasAndPath(@Valid @RequestBody CatalogNameToSpellingVO reqVO) {
        CmsColumnDO parent = cmsColumnService.getCatalog(reqVO.getParentId());
        String spelling = ChineseSpelling.getCapitalizedSpelling(reqVO.getName()).toLowerCase();
        String alias = spelling;
        String path = spelling + StrUtils.SLASH;
        if (Objects.nonNull(parent)) {
            alias = parent.getAlias() + StrUtils.Underline + alias;
            path = parent.getClassUrl() + path;
        }
        return success(Map.of("alias", alias, "path", path));
    }

    @PutMapping("/sort")
    @Operation(summary = "栏目排序")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:sort')")
    public CommonResult<Boolean> sortCatalog(@Valid @RequestBody CmsCatalogSortReqVO reqVO) {
        if (reqVO.getSort() == null || reqVO.getSort() == 0) {
            throw exception(COLUMN_MANAGER_SORT_ERROR);
        }
        cmsColumnService.sortCatalog(reqVO);
        return success(true);
    }

    @PutMapping("/publish")
    @Operation(summary = "发布栏目")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:publish')")
    public CommonResult<String> publish(@Valid @RequestBody CmsPublishCatalogReqVO reqVO) {
        List<Long> ids = reqVO.getIds();
        if (ids.size() == 1) {
            CmsColumnDO catalog = cmsColumnService.getCatalog(ids.getFirst());
            if (!reqVO.getPublishChild() && !reqVO.getPublishDetail() &&
                    (!catalog.isStaticize() || !catalog.isVisible()
                            || catalog.getCatalogType().equals(CatalogType_Link.ID))) {
                throw exception(CATALOG_CANNOT_PUBLISH);
            }
        }


        AsyncTask task = this.publishService.publishCatalog(new HashSet<>(ids), reqVO.getPublishChild(), reqVO.getPublishDetail(),
                reqVO.getPublishStatus());
        return success(task.getTaskId());
    }

    @PutMapping("/visible")
    @Operation(summary = "显隐栏目")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:publish')")
    public CommonResult<Boolean> changeVisible(@Valid @RequestBody CmsCatalogSortReqVO reqVO) {
        cmsColumnService.changeVisible(reqVO.getId(), reqVO.getVisible());
        return success(true);
    }

    @PutMapping("/merge")
    @Operation(summary = "合并栏目")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:publish')")
    public CommonResult<String> mergeCatalog(@Valid @RequestBody CmsCatalogSortReqVO reqVO) {
        Long userId = getLoginUserId();
        AdminUserRespDTO operator = adminUserApi.getUser(userId);
        AsyncTask task = cmsColumnService.mergeCatalogs(reqVO.getId(), reqVO.getMergeIds(), operator);
        return success(task.getTaskId());
    }

    @PostMapping("/move/{from}/{to}")
    @Operation(summary = "移动栏目")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:publish')")
    public CommonResult<String> moveCatalog(@PathVariable("from") @NotNull @Min(0) Long fromCatalogId,
                                            @PathVariable("to") @NotNull @Min(0) Long toCatalogId) {
        if ((!IdUtils.validate(toCatalogId) && !IdUtils.validate(fromCatalogId)) || fromCatalogId.equals(toCatalogId)) {
            throw exception(CATALOG_MOVE_TO_SELF_OR_CHILD);
        }
        CmsColumnDO fromCatalog = cmsColumnService.getCatalog(fromCatalogId);
        CmsColumnDO toCatalog = cmsColumnService.getCatalog(toCatalogId);

        // 目标栏目不能是源栏目的子栏目或自身，且目标栏目不是当前栏目的父级栏目
        boolean isSelfOfChild = toCatalog.getParentList().startsWith(fromCatalog.getParentList())
                || toCatalog.getId().equals(fromCatalog.getParentId());
        if (isSelfOfChild) {
            throw exception(CATALOG_MOVE_TO_SELF_OR_CHILD);
        }

        AsyncTask task = cmsColumnService.moveCatalog(fromCatalog, toCatalog);
        return success(task.getTaskId());
    }


    @GetMapping("/tree")
    @Operation(summary = "获得栏目树结构")
    @Parameter(name = "id", description = "栏目编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<String> getCatalogTree(@RequestParam("id") Long catalogId) {
        Long siteId = ServletUtils.getCurrentSite();
        String tree = cmsColumnService.getCatalogTree(siteId, catalogId);
        return success(tree);
    }


    @PostMapping("/clear")
    @Operation(summary = "清空栏目")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:delete')")
    public CommonResult<String> clearCatalog(@RequestBody ClearCatalogReqVO reqVO) {
        AdminUserRespDTO user = adminUserApi.getUser(getLoginUserId());
        reqVO.setOperator(user);
        AsyncTask task = cmsColumnService.clearCatalog(reqVO);
        return success(task.getTaskId());
    }

    @GetMapping("/extends")
    @Operation(summary = "获取栏目扩展配置")
    @Parameter(name = "id", description = "栏目编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<Map<String, Object>> getCatalogExtends(@RequestParam("id") Long catalogId) {
        CmsColumnDO catalog = cmsColumnService.getCatalog(catalogId);

        Map<String, Object> configProps = ConfigPropertyUtils.parseConfigProps(catalog.getConfigProps(),
                CmsPropertyService.UseType.Catalog);
        configProps.put("siteId", catalog.getSiteId());
        configProps.put("PreviewPrefix", SiteUtils.getResourcePreviewPrefix(this.siteService.getSite(catalog.getSiteId())));

        return success(configProps);
    }

    @PutMapping("/extends/{catalogId}")
    @Operation(summary = "保存栏目扩展配置")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:update')")
    public CommonResult<Boolean> saveCatalogExtends(@PathVariable("catalogId") Long catalogId,
                                                    @RequestBody @NotNull Map<String, String> configs) {
        cmsColumnService.saveCatalogExtends(catalogId, configs);
        return success(true);
    }


    @PutMapping("/apply_children/config_props")
    @Operation(summary = "扩展配置应用到子栏目")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:update')")
    public CommonResult<Boolean> applyConfigPropsToChildren(@RequestBody @Validated CatalogApplyConfigPropsReqVO reqVO) {
        cmsColumnService.applyConfigPropsToChildren(reqVO);
        return success(true);
    }

    @PutMapping("/apply_children/publish_pipe")
    @Operation(summary = "发布通道配置应用到子栏目")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:update')")
    public CommonResult<Boolean> applyPublishPipePropsToChildren(@RequestBody @Validated CatalogApplyConfigPropsReqVO reqVO) {
        cmsColumnService.applyPublishPipePropsToChildren(reqVO);
        return success(true);
    }


    @PostMapping("/batch_setting")
    @Operation(summary = "批量设置栏目属性")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:update')")
    public CommonResult<Boolean> batchSetting(@RequestBody @Validated CatalogBatchSettingReqVO reqVO) {
        cmsColumnService.batchSetting(reqVO);
        return success(true);
    }

    @GetMapping("/test")
    @Operation(summary = "测试")
    public CommonResult<Boolean> test() {
        //cmsColumnService.test();

        //return error(401, "用户未登录");
        return success(true);
    }
}