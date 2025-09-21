package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.dal.dao.CmsContentDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 内容信息 Service 接口
 *
 * @author Lilia
 */
public interface CmsContentService {

    CmsContentDAO dao();

    /**
     * 创建内容信息
     *
     */
    AsyncTask addContent(IContent<?> content);
    /**
     * 更新内容信息
     *
     */
    AsyncTask saveContent(IContent<?> content);
    /**
     * 删除内容信息
     *
     * @param ids 编号
     */
    void deleteContent(String taskId, List<Long> ids, AdminUserRespDTO operator);

    /**
     * 获得内容信息
     *
     * @param id 编号
     * @return 内容信息
     */
    CmsContentDO getContent(Long id);

    /**
     * 获得内容信息分页
     *
     * @param pageReqVO 分页查询
     * @return 内容信息分页
     */
    PageResult<CmsContentDO> getContentPage(CmsContentPageReqVO pageReqVO);

    String getContentLink(CmsContentDO content, int i, String publishPipeCode, boolean isPreview, Long catalogId);

    PageResult<CmsContentDO> getContentPageByQuery(PageParam page, LambdaQueryWrapper<CmsContentDO> query);

    PageResult<CmsContentDO> getContentPageByQuery(PageParam page, MPJLambdaWrapper<CmsContentDO> query);

    List<CmsContentDO> getContentListByQuery(MPJLambdaWrapper<CmsContentDO> query);

    Long getContentCountByQuery(MPJLambdaWrapper<CmsContentDO> query);
    CmsContentDO getContentByQuery(MPJLambdaWrapper<CmsContentDO> query);

    List<CmsContentDO> selectListByQuery(LambdaQueryWrapper<CmsContentDO> query);

    /**
     * 校验重复标题，存在重复标题返回true
     *
     * @param siteId 站点ID
     * @param catalogId 栏目ID
     * @param contentId 内容ID
     * @param title 标题
     * @return 结构
     */
    boolean checkSameTitle(Long siteId, Long catalogId, Long contentId, String title);

    Long selectCount(LambdaQueryWrapper<CmsContentDO> queryWrapper);

    /**
     * 删除指定内容静态文件
     */
    void deleteStaticFiles(CmsContentDO content, List<CmsColumnDO> catalogs);
    /**
     * 删除指定栏目内容
     */
    void deleteContentsByCatalog(Long catalogId, String ancestors, boolean includeChild, AdminUserRespDTO operator);
    /**
     * 转移内容
     */
    void move(@Valid OpContentReqVO reqVO);
    void moveContent(CmsContentDO content, CmsColumnDO sourceCatalog, CmsColumnDO targetCatalog, AdminUserRespDTO operator);

    /**
     * 复制内容
     */
    void copy(@Valid OpContentReqVO reqVO);
    /**
     * 置顶
     */
    void setTop(@Valid OpContentReqVO reqVO);
    /**
     * 取消置顶
     */
    void cancelTop(@Valid OpContentReqVO reqVO);
    /**
     * 排序，将指定内容排到目标内容之前
     */
    void sort(@Valid SortContentReqVO reqVO);

    /**
     * 下线内容
     */
    void offline(List<Long> ids, AdminUserRespDTO operator);
    /**
     * 待发布指定内容
     */
    void toPublish(List<Long> ids, AdminUserRespDTO operator);

    /**
     * 锁定内容
     *
     * @param contentId 内容ID
     * @param operator 操作人
     */
    void lock(Long contentId, String operator);
    /**
     * 解锁内容
     *
     * @param contentId 内容ID
     * @param operator 操作人
     */
    void unLock(Long contentId, String operator);

    List<CmsContentDO> getRecycleList(List<Long> contentIds);
    /**
     * 恢复回收站删除的内容到指定栏目
     */
    void recoverContents(List<Long> backupIds, Long userId);

    void deleteRecycleContents(List<Long> contentIds);

    void updateLikeCount(Long dataId, Integer voteType, Integer oldVoteType);

    void customDeleteContent(String tableName, Long id);

    void test(AdminUserRespDTO user);

    DeleteProgressVO getDeleteProgress(String taskId);

    List<CmsClassificationsRespVO> getClassifications(Long contentId);


}