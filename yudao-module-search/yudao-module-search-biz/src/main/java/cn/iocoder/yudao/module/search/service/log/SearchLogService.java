package cn.iocoder.yudao.module.search.service.log;

import java.util.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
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
     */
    void addSearchLog(String source, String query, HttpServletRequest request);


    /**
     * 删除搜索日志
     *
     * @param ids 编号
     */
    void deleteLog(List<Long> ids);

    /**
     * 获得搜索日志分页
     *
     * @param pageReqVO 分页查询
     * @return 搜索日志分页
     */
    PageResult<SearchLogDO> getLogPage(SearchLogPageReqVO pageReqVO);

    PageResult<SearchLogDO> getLogPageByQuery(PageParam pageParam, LambdaQueryWrapper<SearchLogDO> wrapper);
}