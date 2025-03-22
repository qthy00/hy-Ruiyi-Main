package cn.iocoder.yudao.module.cms.service.media;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.service.HasDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsImageDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsImageDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 图片 Service 接口
 *
 * @author Lilia
 */
public interface CmsImageService extends HasDAO<CmsImageDAO> {

    /**
     * 获取图集中的图片列表
     *
     * @param contentId 内容ID
     */
    List<CmsImageDO> getAlbumImages(Long contentId);

    /**
     * 创建图片
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createImage(@Valid CmsImageSaveReqVO createReqVO);

    /**
     * 更新图片
     *
     * @param updateReqVO 更新信息
     */
    void updateImage(@Valid CmsImageSaveReqVO updateReqVO);

    /**
     * 删除图片
     *
     * @param id 编号
     */
    void deleteImage(Long id);

    /**
     * 获得图片
     *
     * @param id 编号
     * @return 图片
     */
    CmsImageDO getImage(Long id);

    /**
     * 获得图片分页
     *
     * @param pageReqVO 分页查询
     * @return 图片分页
     */
    PageResult<CmsImageDO> getImagePage(CmsImagePageReqVO pageReqVO);

    void beforeSiteDelete(CmsSiteDO site);
}