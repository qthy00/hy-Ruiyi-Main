package cn.iocoder.yudao.module.search.service.word;

import java.util.*;

import cn.iocoder.yudao.module.search.dal.dataobject.log.SearchLogDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.*;
import cn.iocoder.yudao.module.search.controller.admin.word.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.word.SearchWordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 搜索词统计 Service 接口
 *
 * @author Lilia
 */
public interface SearchWordService {

    /**
     * 创建搜索词数据
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWord(@Valid SearchWordSaveReqVO createReqVO);

    /**
     * 编辑搜索词数据
     *
     * @param updateReqVO 更新信息
     */
    void updateWord(@Valid SearchWordSaveReqVO updateReqVO);

    /**
     * 删除搜索词统计
     *
     * @param ids 编号
     */
    void deleteWord(List<Long> ids);

    /**
     * 获得搜索词统计
     *
     * @param id 编号
     * @return 搜索词统计
     */
    SearchWordDO getSearchWord(Long id);
    SearchWordDO getSearchWord(String word, String source);

    /**
     * 获得搜索词统计分页
     *
     * @param pageReqVO 分页查询
     * @return 搜索词统计分页
     */
    PageResult<SearchWordDO> getWordPage(SearchWordPageReqVO pageReqVO);

    /**
     * 搜索词计数
     */
    void increaseSearchCount(SearchWordDO searchWord);
    /**
     * 搜索词置顶
     */
    void setTop(@Valid SearchWordToppingReqVO reqVO);
    /**
     * 搜索词取消置顶
     */
    void cancelTop(@Valid SearchWordToppingReqVO reqVO);

    PageResult<SearchWordDO> getWordPageByQuery(PageParam pageParam, LambdaQueryWrapper<SearchWordDO> wrapper);
}