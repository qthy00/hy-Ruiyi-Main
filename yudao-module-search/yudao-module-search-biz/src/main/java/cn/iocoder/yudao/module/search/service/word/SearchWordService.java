package cn.iocoder.yudao.module.search.service.word;

import java.util.*;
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
     * 创建搜索词统计
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWord(@Valid SearchWordSaveReqVO createReqVO);

    /**
     * 更新搜索词统计
     *
     * @param updateReqVO 更新信息
     */
    void updateWord(@Valid SearchWordSaveReqVO updateReqVO);

    /**
     * 删除搜索词统计
     *
     * @param id 编号
     */
    void deleteWord(Long id);

    /**
     * 获得搜索词统计
     *
     * @param id 编号
     * @return 搜索词统计
     */
    SearchWordDO getWord(Long id);

    /**
     * 获得搜索词统计分页
     *
     * @param pageReqVO 分页查询
     * @return 搜索词统计分页
     */
    PageResult<SearchWordDO> getWordPage(SearchWordPageReqVO pageReqVO);

}