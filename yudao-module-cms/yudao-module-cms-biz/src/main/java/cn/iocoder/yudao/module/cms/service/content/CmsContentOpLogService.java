package cn.iocoder.yudao.module.cms.service.content;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentOpLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 内容操作记录 Service 接口
 *
 * @author Lilia
 */
public interface CmsContentOpLogService {

    /**
     * 创建内容操作记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createContentOpLog(@Valid CmsContentOpLogSaveReqVO createReqVO);

    /**
     * 更新内容操作记录
     *
     * @param updateReqVO 更新信息
     */
    void updateContentOpLog(@Valid CmsContentOpLogSaveReqVO updateReqVO);

    /**
     * 删除内容操作记录
     *
     * @param id 编号
     */
    void deleteContentOpLog(Long id);

    /**
     * 获得内容操作记录
     *
     * @param id 编号
     * @return 内容操作记录
     */
    CmsContentOpLogDO getContentOpLog(Long id);

    /**
     * 获得内容操作记录分页
     *
     * @param pageReqVO 分页查询
     * @return 内容操作记录分页
     */
    PageResult<CmsContentOpLogDO> getContentOpLogPage(CmsContentOpLogPageReqVO pageReqVO);

}