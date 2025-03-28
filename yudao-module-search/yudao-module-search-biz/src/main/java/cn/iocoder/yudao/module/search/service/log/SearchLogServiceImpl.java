package cn.iocoder.yudao.module.search.service.log;

import cn.iocoder.yudao.framework.common.util.IP2RegionUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.search.dal.dataobject.word.SearchWordDO;
import cn.iocoder.yudao.module.search.service.stat.SearchWordHourStatService;
import cn.iocoder.yudao.module.search.service.word.SearchWordService;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import cn.iocoder.yudao.module.search.controller.admin.log.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.log.SearchLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.search.dal.mysql.log.SearchLogMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.*;

/**
 * 搜索日志 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class SearchLogServiceImpl implements SearchLogService {


    private final SearchLogMapper logMapper;

    private final AsyncTaskManager asyncTaskManager;

    private final SearchWordService searchWordStatService;

    private final SearchWordHourStatService searchWordHourStatService;

    @Override
    public void addSearchLog(String source, String query, HttpServletRequest request) {
        final String userAgent = ServletUtils.getUserAgent(request);
        final String ip = ServletUtils.getClientIP();
        final String referer = ServletUtils.getReferer(request);
        final LocalDateTime logTime = LocalDateTime.now();
        asyncTaskManager.execute(() -> {
            SearchLogDO sLog = new SearchLogDO();
            sLog.setId(IdUtils.getSnowflakeId());
            sLog.setWord(query);
            sLog.setIp(ip);
            sLog.setLocation(IP2RegionUtils.ip2Region(ip));
            sLog.setUserAgent(userAgent);
            sLog.setReferer(referer);
            sLog.setClientType(ServletUtils.getDeviceType(userAgent));
            sLog.setSource(source);
            logMapper.insert(sLog);

            SearchWordDO searchWord = searchWordStatService.getSearchWord(sLog.getWord(), sLog.getSource());
            searchWordStatService.increaseSearchCount(searchWord);
            searchWordHourStatService.handleSearchLog(searchWord, sLog.getCreateTime());
        });
    }

    @Override
    public void deleteLog(List<Long> ids) {
        // 删除
        logMapper.deleteByIds(ids);
    }


    @Override
    public PageResult<SearchLogDO> getLogPage(SearchLogPageReqVO pageReqVO) {
        return logMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<SearchLogDO> getLogPageByQuery(PageParam pageParam, LambdaQueryWrapper<SearchLogDO> wrapper) {
        return logMapper.selectPage(pageParam, wrapper);
    }


}