package cn.iocoder.yudao.module.member.service.searchHistory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.admin.searchHistory.vo.MemberSearchHistoryPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.searchHistory.vo.MemberSearchHistorySaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.searchHistory.MemberSearchHistoryDO;
import cn.iocoder.yudao.module.member.dal.mysql.searchHistory.MemberSearchHistoryMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.SEARCH_HISTORY_NOT_EXISTS;

/**
 * 用户搜索记录表 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class MemberSearchHistoryServiceImpl implements MemberSearchHistoryService {

    @Resource
    private MemberSearchHistoryMapper searchHistoryMapper;

    @Override
    public Long createSearchHistory(MemberSearchHistorySaveReqVO createReqVO) {
        // 插入
        MemberSearchHistoryDO searchHistory = BeanUtils.toBean(createReqVO, MemberSearchHistoryDO.class);
        searchHistoryMapper.insert(searchHistory);
        // 返回
        return searchHistory.getId();
    }

    @Override
    public void updateSearchHistory(MemberSearchHistorySaveReqVO updateReqVO) {
        // 校验存在
        validateSearchHistoryExists(updateReqVO.getId());
        // 更新
        MemberSearchHistoryDO updateObj = BeanUtils.toBean(updateReqVO, MemberSearchHistoryDO.class);
        searchHistoryMapper.updateById(updateObj);
    }

    @Override
    public void deleteSearchHistory(Long id) {
        // 校验存在
        validateSearchHistoryExists(id);
        // 删除
        searchHistoryMapper.deleteById(id);
    }

    private void validateSearchHistoryExists(Long id) {
        if (searchHistoryMapper.selectById(id) == null) {
            throw exception(SEARCH_HISTORY_NOT_EXISTS);
        }
    }

    @Override
    public MemberSearchHistoryDO getSearchHistory(Long id) {
        return searchHistoryMapper.selectById(id);
    }

    @Override
    public PageResult<MemberSearchHistoryDO> getSearchHistoryPage(MemberSearchHistoryPageReqVO pageReqVO) {
        return searchHistoryMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MemberSearchHistoryDO> getSearchHistoryList() {
        return null;
    }

}