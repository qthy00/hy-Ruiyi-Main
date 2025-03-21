package cn.iocoder.yudao.module.search.service.stat;

import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.module.search.dal.dataobject.stat.SearchWordHourStatDO;
import cn.iocoder.yudao.module.search.dal.dataobject.word.SearchWordDO;
import cn.iocoder.yudao.module.search.dal.mysql.stat.SearchWordHourStatMapper;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 搜索词小时统计数据 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class SearchWordHourStatServiceImpl implements SearchWordHourStatService {

    private final SearchWordHourStatMapper searchWordHourStatMapper;

    private final StringRedisTemplate stringRedisTemplate;

    private final AsyncTaskManager asyncTaskManager;

    private static final String CACHE_PREFIX = "search:word:hour:";


    @Override
    public void handleSearchLog(SearchWordDO wordStat, LocalDateTime evtTime) {
        this.asyncTaskManager.execute(() -> {
            // redis 小时检索数+1
            // 构造 Redis Key (基于小时)
            String cacheKey = CACHE_PREFIX + evtTime.format(DateUtils.FORMAT_YYYYMMDDHH);
            // 获取单词 ID
            String wordId = wordStat.getId().toString();
            // Redis Hash 结构中，该 wordId 的计数 +1
            stringRedisTemplate.opsForHash().increment(cacheKey, wordId, 1);
        });
    }

    @Override
    public List<SearchWordHourStatDO> getListByQuery(LambdaQueryWrapper<SearchWordHourStatDO> wrapper) {
        return searchWordHourStatMapper.selectList(wrapper);
    }

    @Override
    public void deleteWordHourStat(List<Long> ids) {
        searchWordHourStatMapper.delete(new LambdaQueryWrapper<SearchWordHourStatDO>()
                .in(SearchWordHourStatDO::getWordId, ids));
    }

}