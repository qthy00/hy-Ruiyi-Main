package cn.iocoder.yudao.module.search.service.stat;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.search.controller.admin.stat.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.stat.SearchWordHourStatDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 搜索词小时统计数据 Service 接口
 *
 * @author Lilia
 */
public interface SearchWordHourStatService {

    /**
     * 创建搜索词小时统计数据
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWordHourStat(@Valid SearchWordHourStatSaveReqVO createReqVO);

    /**
     * 更新搜索词小时统计数据
     *
     * @param updateReqVO 更新信息
     */
    void updateWordHourStat(@Valid SearchWordHourStatSaveReqVO updateReqVO);

    /**
     * 删除搜索词小时统计数据
     *
     * @param id 编号
     */
    void deleteWordHourStat(Long id);

    /**
     * 获得搜索词小时统计数据
     *
     * @param id 编号
     * @return 搜索词小时统计数据
     */
    SearchWordHourStatDO getWordHourStat(Long id);

    /**
     * 获得搜索词小时统计数据分页
     *
     * @param pageReqVO 分页查询
     * @return 搜索词小时统计数据分页
     */
    PageResult<SearchWordHourStatDO> getWordHourStatPage(SearchWordHourStatPageReqVO pageReqVO);

}