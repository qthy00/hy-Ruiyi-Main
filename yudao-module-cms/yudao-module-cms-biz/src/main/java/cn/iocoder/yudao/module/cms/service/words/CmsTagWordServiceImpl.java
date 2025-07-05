package cn.iocoder.yudao.module.cms.service.words;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.ChineseSpelling;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordGroupDO;
import cn.iocoder.yudao.module.cms.utils.SortUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsTagWordMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 标签词 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsTagWordServiceImpl implements CmsTagWordService {

    private static final String DEFAULT_TYPE = "common";
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private CmsTagWordMapper tagWordMapper;
    @Resource
    private CmsTagWordGroupService tagWordGroupService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTagWord(CmsTagWordSaveReqVO createReqVO) {
        CmsTagWordDO tagWord = BeanUtils.toBean(createReqVO, CmsTagWordDO.class);
        RLock lock = redissonClient.getLock("TagWord");
        lock.lock();
        try {
            // 插入
            checkUnique(createReqVO.getGroupId(), null, createReqVO.getWord(), createReqVO.getCode());
            CmsTagWordGroupDO group = tagWordGroupService.getTagWordGroup(createReqVO.getGroupId());
            tagWord.setOwner(group.getOwner());
            if (Objects.isNull(tagWord.getSortFlag())) {
                tagWord.setSortFlag(SortUtils.getDefaultSortValue());
            }
            tagWord.setId(IdUtils.getSnowflakeId());
            if (StringUtils.isBlank(tagWord.getType())) {
                tagWord.setType(DEFAULT_TYPE);
            }
            tagWordMapper.insert(tagWord);
            group.setWordTotal(group.getWordTotal() + 1);
            tagWordGroupService.updateTagWordGroup(group);
        } finally {
            lock.unlock();
        }
        // 返回
        return tagWord.getId();
    }

    @Override
    public void createTagWord(CmsTagWordDO createReqVO) {
        createReqVO.setId(IdUtils.getSnowflakeId());
        tagWordMapper.insert(createReqVO);
    }

    @Override
    public List<String> batchAddTagWord(CmsTagWordBatchSaveReqVO reqVO) {
        RLock lock = redissonClient.getLock("TagWord");
        lock.lock();
        List<CmsTagWordDO> insertList = new ArrayList<>();
        try {
            CmsTagWordGroupDO group = tagWordGroupService.getTagWordGroup(reqVO.getGroupId());

            // 去重 & 非空过滤
            Set<String> uniqueWords = reqVO.getWords().stream()
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toSet());

            // 一次性查出所有已存在的
            List<String> existingWords = tagWordMapper.selectList(new LambdaQueryWrapper<CmsTagWordDO>()
                            .eq(CmsTagWordDO::getGroupId, reqVO.getGroupId())
                            .in(CmsTagWordDO::getWord, uniqueWords))
                    .stream()
                    .map(CmsTagWordDO::getWord)
                    .toList();

            insertList  = uniqueWords.stream()
                    .filter(word -> !existingWords.contains(word))
                    .map(word -> {
                        CmsTagWordDO tagWord = new CmsTagWordDO();
                        tagWord.setId(IdUtils.getSnowflakeId());
                        tagWord.setGroupId(reqVO.getGroupId());
                        tagWord.setOwner(group.getOwner());
                        tagWord.setWord(word);
                        tagWord.setSortFlag(SortUtils.getDefaultSortValue());
                        tagWord.setForList(false);
                        tagWord.setType(DEFAULT_TYPE);
                        tagWord.setCode(ChineseSpelling.getCapitalizedSpelling(word).toLowerCase());
                        return tagWord;
                    }).toList();

            // 批量插入
            if (!insertList.isEmpty()) {
                tagWordMapper.insertBatch(insertList);

                group.setWordTotal(group.getWordTotal() + insertList.size());
                tagWordGroupService.updateTagWordGroup(group);
            }

            if (!existingWords.isEmpty()) {
                return existingWords;
            }
        } finally {
            lock.unlock();
        }
        return List.of();
    }

    @Override
    public void updateTagWord(CmsTagWordSaveReqVO updateReqVO) {
        // 校验存在
        validateTagWordExists(updateReqVO.getId());
        checkUnique(updateReqVO.getGroupId(), updateReqVO.getId(), updateReqVO.getWord(), updateReqVO.getCode());
        // 更新
        CmsTagWordDO updateObj = BeanUtils.toBean(updateReqVO, CmsTagWordDO.class);
        if (StringUtils.isBlank(updateReqVO.getType())) {
            updateObj.setType(DEFAULT_TYPE);
        }
        tagWordMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTagWord(List<Long> ids) {
        RLock lock = redissonClient.getLock("TagWord");
        lock.lock();
        try {
            List<CmsTagWordDO> tagWords = tagWordMapper.selectList(new LambdaQueryWrapperX<CmsTagWordDO>()
                    .in(CmsTagWordDO::getId, ids));
            Map<Long, Integer> groupWordDecrease = new HashMap<>();
            tagWords.forEach(tag -> {
                groupWordDecrease.put(tag.getGroupId(), groupWordDecrease.getOrDefault(tag.getGroupId(), 0) + 1);
            });
            tagWordMapper.deleteByIds(ids);
            groupWordDecrease.forEach((groupId, wordTotal) -> {
                CmsTagWordGroupDO group = tagWordGroupService.getTagWordGroup(groupId);
                group.setWordTotal(group.getWordTotal() - wordTotal);
                tagWordGroupService.updateTagWordGroup(group);
            });
        } finally {
            lock.unlock();
        }
    }

    private void validateTagWordExists(Long id) {
        if (tagWordMapper.selectById(id) == null) {
            throw exception(TAG_WORD_NOT_EXISTS);
        }
    }

    @Override
    public CmsTagWordDO getTagWord(Long id) {
        CmsTagWordDO wordDO = tagWordMapper.selectById(id);
        if (wordDO == null) {
            throw exception(TAG_WORD_NOT_EXISTS);
        }
        return wordDO;
    }

    @Override
    public List<CmsTagWordDO> getTagWords(List<Long> tagIds) {
        if(tagIds.isEmpty()) return List.of();
        return tagWordMapper.selectByIds(tagIds);
    }

    @Override
    public PageResult<CmsTagWordDO> getTagWordPage(CmsTagWordPageReqVO pageReqVO) {
        return tagWordMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CmsTagWordDO> selectListBySiteId(Long siteId) {
        return tagWordMapper.selectList(
                new LambdaQueryWrapperX<CmsTagWordDO>()
                        .eq(CmsTagWordDO::getOwner, siteId)
                        .orderByAsc(CmsTagWordDO::getSortFlag)
        );
    }

    @Override
    public long selectCountByOwner(Long siteId) {
        return tagWordMapper.selectCount(CmsTagWordDO::getOwner, siteId);
    }

    @Override
    public void deleteByQuery(LambdaQueryWrapper<CmsTagWordDO> wrapper) {
        tagWordMapper.delete(wrapper);
    }

    @Override
    public List<CmsTagWordDO> getTagWordList(Long groupId, String query) {
        return tagWordMapper.selectList(
                new LambdaQueryWrapperX<CmsTagWordDO>()
                        .eq(CmsTagWordDO::getGroupId, groupId)
                        .likeIfPresent(CmsTagWordDO::getWord, query)
                        .orderByDesc(CmsTagWordDO::getSortFlag)
                        .orderByDesc(CmsTagWordDO::getId)
        );
    }

    @Override
    public Map<String, List<CmsTagWordRespVO>> getContentTypeTagMap(Long siteId) {
        List<CmsTagWordDO> tagWords = this.selectListBySiteId(siteId);
        if (CollUtil.isEmpty(tagWords)) {
            return Collections.emptyMap();
        }

        List<CmsTagWordRespVO> respList = BeanUtils.toBean(tagWords, CmsTagWordRespVO.class);

        Map<String, List<CmsTagWordRespVO>> map = respList.stream()
                .filter(tag -> StrUtil.isNotBlank(tag.getType()))
                .collect(Collectors.groupingBy(CmsTagWordRespVO::getType, LinkedHashMap::new, Collectors.toList()));

        List<CmsTagWordRespVO> commonList = map.get(DEFAULT_TYPE);
        // 将 common 标签添加到每个非 common 类型中
        if (CollUtil.isNotEmpty(commonList)) {
            for (Map.Entry<String, List<CmsTagWordRespVO>> entry : map.entrySet()) {
                if (!entry.getKey().equals(DEFAULT_TYPE)) {
                    List<CmsTagWordRespVO> mergedList = new ArrayList<>(entry.getValue());
                    mergedList.addAll(commonList);
                    entry.setValue(mergedList);
                }
            }
        }
        // 移除 common 类型本身
        map.remove(DEFAULT_TYPE);

        return map;
    }

    @Override
    public Set<Long> getTagIds(List<String> tagCodes) {
        if(CollUtil.isEmpty(tagCodes)){
            return Collections.emptySet();
        }
        return tagWordMapper.selectList(new LambdaQueryWrapper<CmsTagWordDO>()
                .select(CmsTagWordDO::getId)
                .in(CmsTagWordDO::getCode, tagCodes))
                .stream().map(CmsTagWordDO::getId)
                .collect(Collectors.toSet());
    }


    private void checkUnique(Long groupId, Long wordId, String word, String code) {
        LambdaQueryWrapper<CmsTagWordDO> query = new LambdaQueryWrapperX<CmsTagWordDO>()
                .eq(CmsTagWordDO::getGroupId, groupId)
                .ne(IdUtils.validate(wordId), CmsTagWordDO::getId, wordId);

        if(code != null) {
            query.and(q -> q
                    .eq(CmsTagWordDO::getWord, word)
                    .or()
                    .eq(CmsTagWordDO::getCode, code));
        }else{
            query.eq(CmsTagWordDO::getWord, word);
        }

        Long count = tagWordMapper.selectCount(query);

        if (count > 0) {
            throw exception(TAG_WORD_WORD_EXISTS, word);
        }
    }

}