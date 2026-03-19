package cn.iocoder.yudao.module.cms.service.column;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.*;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.site.vo.SiteDefaultTemplateDTO;
import cn.iocoder.yudao.module.cms.controller.app.category.vo.AppCmsCatalogListReqVO;
import cn.iocoder.yudao.module.cms.controller.app.category.vo.AppCmsColumnTreeRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.product.api.spu.dto.ProductSpuPageRespVO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 栏目管理 Service 接口
 *
 * @author Lilia
 */
public interface CmsColumnService {

    /**
     * 创建栏目管理
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createColumnManager(@Valid CmsColumnSaveReqVO createReqVO);
    void createCatalog(@Valid CmsColumnDO createReqVO);
    /**
     * 批量添加栏目
     *
     * @param reqVO 创建信息
     */
    void batchAddCatalog(@Valid CmsColumnBatchSaveReqVO reqVO);
    /**
     * 更新栏目管理
     *
     * @param updateReqVO 更新信息
     */
    void updateColumnManager(@Valid CmsColumnUpdateReqVO updateReqVO);
    void updateColumnManager(CmsColumnDO updateReqVO);

    /**
     * 删除栏目管理
     *
     * @param id 编号
     */
    void deleteColumnManager(Long id, Long userId);

    /**
     * 根据栏目别名查找栏目数据
     *
     * @param siteId 站点ID
     * @param alias 别名
     * @return 栏目
     */
    CmsColumnDO getCatalogByAlias(Long siteId, String alias);
    CmsColumnDO getCatalog(Long id);
    /**
     * 获得栏目管理列表
     *
     * @param listReqVO 查询条件
     * @return 栏目管理列表
     */
    List<CmsColumnDO> getColumnManagerList(CmsColumnListReqVO listReqVO);
    List<CmsColumnDO> selectListBySiteId(Long siteId);
    List<CmsColumnDO> selectListByQuery(LambdaQueryWrapper<CmsColumnDO> query);


    PageResult<CmsColumnDO> getPageByQuery(PageParam pageParam, LambdaQueryWrapper<CmsColumnDO> query);

    Map<Long, CmsColumnDO> getCatalogMap(Set<Long> allCategoryIds);
    /**
     * 批量导入栏目
     *
     * @param importColumns 导入栏目列表
     * @param importReqVO     请求
     * @return 导入结果
     */
    CmsColumnImportRespVO importColumnList(List<CmsColumnImportExcelVO> importColumns, CmsColumnImportReqVO importReqVO);

    CmsColumnTagRespVO getColumnTagList(Long id, Long siteId);

    CmsColumnSubjectTreeVO getSubjectInfo(Long id);

    List<String> getAllowedContentTypes(Long catalogId, Long siteId);

    /**
     * 向指定栏目下添加所属的商品ID
     * @param reqVO  包含ids
     * @return 是否成功
     */
    boolean addGoods(CmsCateAddGoodsReqVO reqVO);
    /**
     * 向指定栏目下所属的商品列表
     * @param pageReqVO  分页请求
     * @return 是否成功
     */
    PageResult<ProductSpuPageRespVO> getSpuPage(CmsCateSpuReqVO pageReqVO);

    boolean removeGoods(CmsCateAddGoodsReqVO reqVO);

    Long getLastId(Long siteId);

    Long selectCountBySiteId(Long siteId);

    /**
     * 获取栏目链接
     *
     * @param catalog
     * @param publishPipeCode
     * @param isPreview
     * @return
     */
    String getCatalogLink(CmsColumnDO catalog, int pageIndex, String publishPipeCode, boolean isPreview);

    String getCatalogListLink(CmsColumnDO catalog, int pageIndex, String publishPipeCode, String contentType, String tag, boolean isPreview);

    /**
     * 栏目排序
     *
     * @param reqVO 栏目信息
     */
    void sortCatalog(@Valid CmsCatalogSortReqVO reqVO);

    /**
     * 栏目内容数变更
     *
     * @param catalogId 栏目ID
     * @param delta 变更数量
     */
    void changeContentCount(Long catalogId, int delta);
    void changeContentCount(Set<Long> catalogIds, int delta);
    /**
     * 改变栏目显示状态
     *
     * @param id
     * @param visible
     */
    void changeVisible(Long id, Boolean visible);

    /**
     * 合并栏目
     */
    AsyncTask mergeCatalogs(Long id, List<Long> mergeIds, AdminUserRespDTO operator);
    /**
     * 转移栏目
     *
     * @param fromCatalog
     * @param toCatalog
     * @return
     */
    AsyncTask moveCatalog(CmsColumnDO fromCatalog, CmsColumnDO toCatalog);

    String getCatalogTree(Long siteId, Long catalogId);
    /**
     * 清空栏目
     */
    AsyncTask clearCatalog(ClearCatalogReqVO reqVO);
    /**
     * 保存栏目扩展配置
     *
     * @param catalogId 栏目ID
     * @param configs 配置信息
     */
    void saveCatalogExtends(Long catalogId, Map<String, String> configs);
    /**
     * 栏目扩展配置应用到指定栏目或子栏目
     *
     * @param reqVO
     * @return
     */
    void applyConfigPropsToChildren(CatalogApplyConfigPropsReqVO reqVO);
    /**
     * 栏目发布通道配置应用到子栏目
     *
     * @param reqVO
     * @return
     */
    void applyPublishPipePropsToChildren(CatalogApplyConfigPropsReqVO reqVO);
    /**
     * 应用站点指定默认模板配置到指定的栏目
     *
     * @param reqVO
     * @return
     */
    void applyDefaultTemplateToCatalog(@Valid SiteDefaultTemplateDTO reqVO);

    void clearCache(CmsColumnDO catalog);

    void deleteByQuery(LambdaQueryWrapper<CmsColumnDO> query);

    /**
     * 处理栏目分类信息
     *
     * @param classifications 分类信息
     * @param contentId 信息ID
     * @param isUpdate 是否更新
     */
    void handleClassifications(List<CmsClassificationsReqVO> classifications, Long contentId, boolean isUpdate);

    /**
     * 获取分类信息的栏目ID列表
     *
     * @param contentId
     * @return
     */
    Set<Long> getCategoryIdsByClassifications(Long contentId);

    void deleteClassificationsByCategoryId(Long contentId, Long categoryId);
    void addClassificationsByCategoryId(Long id, CmsColumnDO toCatalog);
    /**
     * 批量设置栏目属性
     *
     * @param reqVO
     * @return
     */
    void batchSetting(CatalogBatchSettingReqVO reqVO);

    void test();


    List<CmsColumnDO> resolveCatalogList(long siteId, CmsColumnDO catalog, String level);

    List<CmsColumnDO> getCmsCatalogListByApp(@Valid AppCmsCatalogListReqVO reqVO);

    List<AppCmsColumnTreeRespVO> getCmsCatalogTreeByApp(@Valid AppCmsCatalogListReqVO reqVO);

    /**
     * 获取子栏目列表
     *
     * @param catalog 栏目
     * @param isLast    是否只获取最后一级
     * @return 子栏目列表
     */
    List<CmsColumnDO> getChildrenCatalogs(CmsColumnDO catalog, Boolean isLast);
}