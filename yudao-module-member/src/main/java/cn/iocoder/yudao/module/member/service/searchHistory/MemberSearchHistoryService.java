package cn.iocoder.yudao.module.member.service.searchHistory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.searchHistory.vo.MemberSearchHistoryPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.searchHistory.vo.MemberSearchHistorySaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.searchHistory.MemberSearchHistoryDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 用户搜索记录表 Service 接口
 *
 * @author Lilia
 */
public interface MemberSearchHistoryService {

    /**
     * 创建用户搜索记录表
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSearchHistory(@Valid MemberSearchHistorySaveReqVO createReqVO);

    /**
     * 更新用户搜索记录表
     *
     * @param updateReqVO 更新信息
     */
    void updateSearchHistory(@Valid MemberSearchHistorySaveReqVO updateReqVO);

    /**
     * 删除用户搜索记录表
     *
     * @param id 编号
     */
    void deleteSearchHistory(Long id);

    /**
     * 获得用户搜索记录表
     *
     * @param id 编号
     * @return 用户搜索记录表
     */
    MemberSearchHistoryDO getSearchHistory(Long id);

    /**
     * 获得用户搜索记录表分页
     *
     * @param pageReqVO 分页查询
     * @return 用户搜索记录表分页
     */
    PageResult<MemberSearchHistoryDO> getSearchHistoryPage(MemberSearchHistoryPageReqVO pageReqVO);

    List<MemberSearchHistoryDO> getSearchHistoryList();

}