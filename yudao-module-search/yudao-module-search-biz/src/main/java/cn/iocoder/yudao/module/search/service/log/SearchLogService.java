package cn.iocoder.yudao.module.search.service.log;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.search.controller.admin.log.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.log.SearchLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 搜索日志 Service 接口
 *
 * @author Lilia
 */
public interface SearchLogService {

    /**
     * 创建搜索日志
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createLog(@Valid SearchLogSaveReqVO createReqVO);

    /**
     * 更新搜索日志
     *
     * @param updateReqVO 更新信息
     */
    void updateLog(@Valid SearchLogSaveReqVO updateReqVO);

    /**
     * 删除搜索日志
     *
     * @param id 编号
     */
    void deleteLog(Long id);

    /**
     * 获得搜索日志
     *
     * @param id 编号
     * @return 搜索日志
     */
    SearchLogDO getLog(Long id);

    /**
     * 获得搜索日志分页
     *
     * @param pageReqVO 分页查询
     * @return 搜索日志分页
     */
    PageResult<SearchLogDO> getLogPage(SearchLogPageReqVO pageReqVO);

}