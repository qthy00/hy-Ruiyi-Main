package cn.iocoder.yudao.module.cms.service.words;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 热词 Service 接口
 *
 * @author Lilia
 */
public interface CmsHotWordService {

    /**
     * 创建热词
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createHotWord(@Valid CmsHotWordSaveReqVO createReqVO);

    /**
     * 更新热词
     *
     * @param updateReqVO 更新信息
     */
    void updateHotWord(@Valid CmsHotWordSaveReqVO updateReqVO);

    /**
     * 删除热词
     *
     * @param ids 编号
     */
    void deleteHotWord(List<Long> ids);

    /**
     * 获得热词
     *
     * @param id 编号
     * @return 热词
     */
    CmsHotWordDO getHotWord(Long id);

    /**
     * 获得热词分页
     *
     * @param pageReqVO 分页查询
     * @return 热词分页
     */
    PageResult<CmsHotWordDO> getHotWordPage(CmsHotWordPageReqVO pageReqVO);

}