package cn.iocoder.yudao.module.search.service.word;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.search.service.stat.SearchWordHourStatService;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.search.controller.admin.word.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.word.SearchWordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import cn.iocoder.yudao.module.search.dal.mysql.word.SearchWordMapper;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.*;

/**
 * 搜索词统计 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class SearchWordServiceImpl implements SearchWordService {


    private final SearchWordMapper wordMapper;

    private final RedissonClient redissonClient;

    private final StringRedisTemplate stringRedisTemplate;

    private final AsyncTaskManager asyncTaskManager;

    private final SearchWordHourStatService searchWordHourStatService;

    private static final String CACHE_KEY = "search:word";

    @Override
    public Long createWord(SearchWordSaveReqVO createReqVO) {
        validateWordExists(createReqVO.getWord(), null);
        // 插入
        SearchWordDO word = BeanUtils.toBean(createReqVO, SearchWordDO.class);
        word.setId(IdUtils.getSnowflakeId());
        word.setTopFlag(0L);
        wordMapper.insert(word);
        // 返回
        return word.getId();
    }

    @Override
    public void updateWord(SearchWordSaveReqVO updateReqVO) {
        // 校验存在
        validateWordExists(updateReqVO.getWord(), updateReqVO.getId());
        // 更新
        SearchWordDO dbWord = BeanUtils.toBean(updateReqVO, SearchWordDO.class);
        wordMapper.updateById(dbWord);
    }

    @Override
    public void deleteWord(List<Long> ids) {
        // 删除
        wordMapper.deleteByIds(ids);
        // 删除小时统计数据
        asyncTaskManager.execute(() -> {
            searchWordHourStatService.deleteWordHourStat(ids);
        });
    }

    private void validateWordExists(String word, Long id) {
       Long count = wordMapper.selectCount(new LambdaQueryWrapperX<SearchWordDO>()
               .eq(SearchWordDO::getWord, word)
               .ne(IdUtils.validate(id), SearchWordDO::getId, id)
       );
       if(count > 0){
           throw exception(WORD_EXISTS);
       }
    }

    private void validateWordExists(Long id) {
        if (wordMapper.selectById(id) == null) {
            throw exception(WORD_NOT_EXISTS);
        }
    }

    @Override
    public SearchWordDO getSearchWord(Long id) {
        return wordMapper.selectById(id);
    }
    @Override
    public SearchWordDO getSearchWord(String word, String source) {
        RLock lock = redissonClient.getLock("CreateSearchWord");
        lock.lock();
        try {
            SearchWordDO opt = wordMapper.selectOne(new LambdaQueryWrapperX<SearchWordDO>()
                    .eqIfPresent(SearchWordDO::getWord, word)
                    .eqIfPresent(SearchWordDO::getSource, source)
                    .isNull(StringUtils.isEmpty(source), SearchWordDO::getSource));
            if (opt != null) {
                return opt;
            }
            SearchWordDO searchWord = new SearchWordDO();
            searchWord.setId(IdUtils.getSnowflakeId());
            searchWord.setWord(word);
            searchWord.setSource(source);
            searchWord.setTopFlag(0L);
            searchWord.setSearchTotal(0L);
            this.wordMapper.insert(searchWord);
            return searchWord;
        } finally {
            lock.unlock();
        }
    }
    @Override
    public PageResult<SearchWordDO> getWordPage(SearchWordPageReqVO pageReqVO) {
        return wordMapper.selectPage(pageReqVO);
    }

    @Override
    public void increaseSearchCount(SearchWordDO searchWord) {
        String wordId = searchWord.getId().toString();
        ZSetOperations<String, String> zSetOps = stringRedisTemplate.opsForZSet();

        // 检查是否存在于 ZSet
        Double score = zSetOps.score(CACHE_KEY, wordId);

        if (Objects.isNull(score)) {
            // 不存在，则设置搜索总数 +1 作为初始分值
            zSetOps.incrementScore(CACHE_KEY, wordId, searchWord.getSearchTotal() + 1);
        } else {
            // 已存在，直接加 1
            zSetOps.incrementScore(CACHE_KEY, wordId, 1);
        }
    }

    @Override
    public void setTop(SearchWordToppingReqVO reqVO) {
        List<SearchWordDO> wordStats = this.wordMapper.selectList(SearchWordDO::getId, reqVO.getWordIds());
        for (SearchWordDO wordStat : wordStats) {
            wordStat.setTopFlag(Instant.now().toEpochMilli());
            wordStat.setTopDate(reqVO.getTopEndTime());
        }
        this.wordMapper.updateBatch(wordStats);
    }

    @Override
    public void cancelTop(SearchWordToppingReqVO reqVO) {
        List<SearchWordDO> wordStats = this.wordMapper.selectList(SearchWordDO::getId, reqVO.getWordIds());
        for (SearchWordDO wordStat : wordStats) {
            wordStat.setTopDate(null);
            wordStat.setTopFlag(0L);
        }
        this.wordMapper.updateBatch(wordStats);
    }

    @Override
    public PageResult<SearchWordDO> getWordPageByQuery(PageParam pageParam, LambdaQueryWrapper<SearchWordDO> wrapper) {
        return wordMapper.selectPage(pageParam, wrapper);
    }

}