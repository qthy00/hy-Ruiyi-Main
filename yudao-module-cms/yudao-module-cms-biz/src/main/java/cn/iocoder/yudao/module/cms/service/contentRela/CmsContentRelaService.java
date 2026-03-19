package cn.iocoder.yudao.module.cms.service.contentRela;

import java.util.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
     */
    void createContentRela(@Valid CmsContentRelaSaveReqVO createReqVO);
    void createContentRela(CmsContentRelaDO createReqVO);

    /**
     * 删除相关内容
     *
     * @param contentId 编号
     */
    void deleteContentRela(Long contentId, List<Long> relaContentIds);


    /**
     * 获得相关内容分页
     *
     * @param pageReqVO 分页查询
     * @return 相关内容分页
     */
    PageResult<CmsContentRelaDO> getContentRelaPage(CmsContentRelaPageReqVO pageReqVO);

    List<CmsContentRelaDO> getRelaList(CmsContentRelaSaveReqVO reqVO);

    PageResult<CmsContentRelaDO> selectPageByQuery(PageParam param, LambdaQueryWrapper<CmsContentRelaDO> q);

    Long selectCountBySiteId(Long siteId);

    void deleteByQuery(LambdaQueryWrapper<CmsContentRelaDO> wrapper);

    void onContentDelete(Long id);
}