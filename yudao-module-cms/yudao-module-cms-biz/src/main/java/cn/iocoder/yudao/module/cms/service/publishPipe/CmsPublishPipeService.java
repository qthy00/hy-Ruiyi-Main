package cn.iocoder.yudao.module.cms.service.publishPipe;

import java.io.IOException;
import java.util.*;

import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp.PublishPipePropUseType;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

/**
 * 发布通道 Service 接口
 *
 * @author Lilia
 */
public interface CmsPublishPipeService {

    /**
     * 创建发布通道
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createPublishPipe(@Valid CmsPublishPipeSaveReqVO createReqVO) throws IOException;
    void createPublishPipe(@Valid CmsPublishPipeDO createReqVO);

    /**
     * 更新发布通道
     *
     * @param updateReqVO 更新信息
     */
    void updatePublishPipe(@Valid CmsPublishPipeSaveReqVO updateReqVO);

    /**
     * 删除发布通道
     *
     * @param id 编号
     */
    void deletePublishPipe(Long id);

    /**
     * 获得发布通道
     *
     * @param id 编号
     * @return 发布通道
     */
    CmsPublishPipeDO getPublishPipe(Long id);

    /**
     * 获得发布通道分页
     *
     * @param pageReqVO 分页查询
     * @return 发布通道分页
     */
    PageResult<CmsPublishPipeDO> getPublishPipePage(CmsPublishPipePageReqVO pageReqVO);

    /**
     * 获取指定站点可用发布通道
     *
     * @param siteId 站点ID
     * @return 结果列表
     */
    List<CmsPublishPipeDO> getPublishPipeList(Long siteId);

    /**
     * 获取站点下指定使用场景的发布通道数据列表
     *
     * @param siteId 站点ID
     * @param useType 使用方式
     * @param props 数据集合
     * @return 结果列表
     */
    List<CmsPublishPipePropVO> getPublishPipeProps(Long siteId,
                                                   PublishPipePropUseType useType,
                                                   Map<String, Map<String, Object>> props);

    List<CmsPublishPipePropVO> getPublishPipePropsInfo(Long siteId,
                                                       PublishPipePropUseType useType);

    /**
     * 获取指定站点所有发布通道
     *
     * @param siteId 站点ID
     * @return 结果列表
     */
    List<CmsPublishPipeDO> getAllPublishPipes(Long siteId);

    /**
     * 获取发布通道属性值
     *
     * @param propKey 发布通道属性唯一标识
     * @param publishPipeCode 发布通道编码
     * @param props 数据集合
     * @return 属性值
     */
    String getPublishPipePropValue(String propKey, String publishPipeCode, Map<String, Map<String, Object>> props);


    List<CmsPublishPipeDO> selectListBySiteId(Long siteId);
    /**
     * 删除指定站点发布通道
     *
     * @param site 站点信息
     */
    void deletePublishPipeBySite(CmsSiteDO site);

    String getPublishPipeName(String publishPipeCode, Long siteId);
}