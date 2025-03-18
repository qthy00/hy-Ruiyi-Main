package cn.iocoder.yudao.module.search.service.log;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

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
public class SearchLogServiceImpl implements SearchLogService {

    @Resource
    private SearchLogMapper logMapper;

    @Override
    public Long createLog(SearchLogSaveReqVO createReqVO) {
        // 插入
        SearchLogDO log = BeanUtils.toBean(createReqVO, SearchLogDO.class);
        logMapper.insert(log);
        // 返回
        return log.getId();
    }

    @Override
    public void updateLog(SearchLogSaveReqVO updateReqVO) {
        // 校验存在
        validateLogExists(updateReqVO.getId());
        // 更新
        SearchLogDO updateObj = BeanUtils.toBean(updateReqVO, SearchLogDO.class);
        logMapper.updateById(updateObj);
    }

    @Override
    public void deleteLog(Long id) {
        // 校验存在
        validateLogExists(id);
        // 删除
        logMapper.deleteById(id);
    }

    private void validateLogExists(Long id) {
        if (logMapper.selectById(id) == null) {
            throw exception(LOG_NOT_EXISTS);
        }
    }

    @Override
    public SearchLogDO getLog(Long id) {
        return logMapper.selectById(id);
    }

    @Override
    public PageResult<SearchLogDO> getLogPage(SearchLogPageReqVO pageReqVO) {
        return logMapper.selectPage(pageReqVO);
    }

}