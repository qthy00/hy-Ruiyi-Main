package cn.iocoder.yudao.module.cms.service.content;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsContentDTO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsContentDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.mq.dto.MqCatalogDTO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.apache.poi.ss.formula.functions.T;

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
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createContent(@Valid CmsContentSaveReqVO createReqVO);

    /**
     * 更新内容信息
     *
     * @param updateReqVO 更新信息
     */
    void updateContent(@Valid CmsContentSaveReqVO updateReqVO);

    /**
     * 删除内容信息
     *
     * @param id 编号
     */
    void deleteContent(Long id);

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

    String getContentLink(CmsContentDO content, int i, String publishPipeCode, boolean isPreview);

    PageResult<CmsContentDO> getContentPageByQuery(PageParam page, LambdaQueryWrapper<CmsContentDO> query);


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
    void deleteStaticFiles(CmsContentDO content);
    /**
     * 删除指定栏目内容
     */
    void deleteContentsByCatalog(Long catalogId, String ancestors, boolean includeChild, AdminUserRespDTO operator);
    /**
     * 转移内容
     */
    void moveContent(CmsContentDO content, CmsColumnDO targetCatalog);

    PageResult<CmsContentDO> selectPage(PageParam pageParam, LambdaQueryWrapper<CmsContentDO> query);
}