package cn.iocoder.yudao.module.search.service.dict;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.search.controller.admin.dict.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.dict.SearchDictWordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.search.dal.mysql.dict.SearchDictWordMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.DICT_WORD_EXISTS;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.DICT_WORD_NOT_EXISTS;


/**
 * 自定义词词库 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class SearchDictWordServiceImpl implements SearchDictWordService {


    private final SearchDictWordMapper dictWordMapper;

    private final StringRedisTemplate stringRedisTemplate;

    private static final String MODIFY_CACHE_KEY = "search:dict:modify:";

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Override
    public void batchAddDictWords(SearchDictWordSaveReqVO reqVO) {

        List<SearchDictWordDO> dictWords = new ArrayList<>();
        for (String word : reqVO.getWords()) {
            if (word.isBlank()) {
                continue;
            }
            Long count = dictWordMapper.selectCount(SearchDictWordDO::getWord, word.trim());
            if(count > 0){
                throw exception(DICT_WORD_EXISTS, word);
            }

            SearchDictWordDO dictWord = new SearchDictWordDO();
            dictWord.setId(IdUtils.getSnowflakeId());
            dictWord.setWordType(reqVO.getWordType());
            dictWord.setWord(word);
            dictWords.add(dictWord);
        }
        // 插入
        dictWordMapper.insertBatch(dictWords);
        stringRedisTemplate.opsForValue().set(MODIFY_CACHE_KEY + reqVO.getWordType(), LocalDateTime.now().format(FORMATTER));
    }


    @Override
    public void deleteDictWord(List<Long> ids) {
        // 删除
        dictWordMapper.deleteByIds(ids);
    }

    private void validateDictWordExists(Long id) {
        if (dictWordMapper.selectById(id) == null) {
            throw exception(DICT_WORD_NOT_EXISTS);
        }
    }

    @Override
    public SearchDictWordDO getDictWord(Long id) {
        return dictWordMapper.selectById(id);
    }

    @Override
    public PageResult<SearchDictWordDO> getDictWordPage(SearchDictWordPageReqVO pageReqVO) {
        return dictWordMapper.selectPage(pageReqVO);
    }

    @Override
    public String getLastModified(String wordType) {
        return stringRedisTemplate.opsForValue().get(MODIFY_CACHE_KEY + wordType);
    }

    @Override
    public List<SearchDictWordDO> selectListByType(String type) {
        return dictWordMapper.selectList(SearchDictWordDO::getWordType, type);
    }

}