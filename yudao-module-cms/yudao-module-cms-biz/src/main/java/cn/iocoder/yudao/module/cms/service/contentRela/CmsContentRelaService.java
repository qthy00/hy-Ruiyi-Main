package cn.iocoder.yudao.module.cms.service.contentRela;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.contentRela.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.contentRela.CmsContentRelaDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 相关内容 Service 接口
 *
 * @author Lilia
 */
public interface CmsContentRelaService {

    /**
     * 创建相关内容
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createContentRela(@Valid CmsContentRelaSaveReqVO createReqVO);

    /**
     * 更新相关内容
     *
     * @param updateReqVO 更新信息
     */
    void updateContentRela(@Valid CmsContentRelaSaveReqVO updateReqVO);

    /**
     * 删除相关内容
     *
     * @param id 编号
     */
    void deleteContentRela(Long id);

    /**
     * 获得相关内容
     *
     * @param id 编号
     * @return 相关内容
     */
    CmsContentRelaDO getContentRela(Long id);

    /**
     * 获得相关内容分页
     *
     * @param pageReqVO 分页查询
     * @return 相关内容分页
     */
    PageResult<CmsContentRelaDO> getContentRelaPage(CmsContentRelaPageReqVO pageReqVO);

}