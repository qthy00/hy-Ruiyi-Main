package cn.iocoder.yudao.module.search.service.stat;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.search.controller.admin.stat.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.stat.SearchWordHourStatDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.search.dal.mysql.stat.SearchWordHourStatMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.*;

/**
 * 搜索词小时统计数据 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SearchWordHourStatServiceImpl implements SearchWordHourStatService {

    @Resource
    private SearchWordHourStatMapper wordHourStatMapper;

    @Override
    public Long createWordHourStat(SearchWordHourStatSaveReqVO createReqVO) {
        // 插入
        SearchWordHourStatDO wordHourStat = BeanUtils.toBean(createReqVO, SearchWordHourStatDO.class);
        wordHourStatMapper.insert(wordHourStat);
        // 返回
        return wordHourStat.getId();
    }

    @Override
    public void updateWordHourStat(SearchWordHourStatSaveReqVO updateReqVO) {
        // 校验存在
        validateWordHourStatExists(updateReqVO.getId());
        // 更新
        SearchWordHourStatDO updateObj = BeanUtils.toBean(updateReqVO, SearchWordHourStatDO.class);
        wordHourStatMapper.updateById(updateObj);
    }

    @Override
    public void deleteWordHourStat(Long id) {
        // 校验存在
        validateWordHourStatExists(id);
        // 删除
        wordHourStatMapper.deleteById(id);
    }

    private void validateWordHourStatExists(Long id) {
        if (wordHourStatMapper.selectById(id) == null) {
            throw exception(WORD_HOUR_STAT_NOT_EXISTS);
        }
    }

    @Override
    public SearchWordHourStatDO getWordHourStat(Long id) {
        return wordHourStatMapper.selectById(id);
    }

    @Override
    public PageResult<SearchWordHourStatDO> getWordHourStatPage(SearchWordHourStatPageReqVO pageReqVO) {
        return wordHourStatMapper.selectPage(pageReqVO);
    }

}