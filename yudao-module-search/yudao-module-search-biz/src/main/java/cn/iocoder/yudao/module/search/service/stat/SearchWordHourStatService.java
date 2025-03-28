package cn.iocoder.yudao.module.search.service.stat;

import java.time.LocalDateTime;
import java.util.List;

import cn.iocoder.yudao.module.search.dal.dataobject.stat.SearchWordHourStatDO;
import cn.iocoder.yudao.module.search.dal.dataobject.word.SearchWordDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 搜索词小时统计数据 Service 接口
 *
 * @author Lilia
 */
public interface SearchWordHourStatService {

    /**
     * 处理搜索日志
     */
    void handleSearchLog(SearchWordDO searchWord, LocalDateTime evtTime);

    List<SearchWordHourStatDO> getListByQuery(LambdaQueryWrapper<SearchWordHourStatDO> wrapper);

    void deleteWordHourStat(List<Long> ids);
}