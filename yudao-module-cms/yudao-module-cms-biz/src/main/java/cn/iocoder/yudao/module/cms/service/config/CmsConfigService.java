package cn.iocoder.yudao.module.cms.service.config;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsConfigDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 网站基础设置 Service 接口
 *
 * @author Lilia
 */
public interface CmsConfigService {

    /**
     * 更新网站基础设置
     *
     * @param updateReqVO 更新信息
     */
    void updateConfig(@Valid CmsConfigSaveReqVO updateReqVO);

    /**
     * 获得网站基础设置
     *
     * @param siteId 站点ID
     * @return 网站基础设置
     */
    CmsConfigDO getConfig(Long siteId);

}