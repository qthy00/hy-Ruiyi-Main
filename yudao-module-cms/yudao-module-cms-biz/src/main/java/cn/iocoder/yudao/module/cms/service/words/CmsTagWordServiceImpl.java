package cn.iocoder.yudao.module.cms.service.words;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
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
            checkUnique(createReqVO.getGroupId(), null, createReqVO.getWord());
            CmsTagWordGroupDO group = tagWordGroupService.getTagWordGroup(createReqVO.getGroupId());
            tagWord.setOwner(group.getOwner());
            if (Objects.isNull(tagWord.getSortFlag())) {
                tagWord.setSortFlag(SortUtils.getDefaultSortValue());
            }
            tagWord.setId(IdUtils.getSnowflakeId());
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
    public List<CmsTagWordDO> batchAddTagWord(CmsTagWordBatchSaveReqVO reqVO) {
        RLock lock = redissonClient.getLock("TagWord");
        lock.lock();
        List<CmsTagWordDO> list;
        try {
            CmsTagWordGroupDO group = tagWordGroupService.getTagWordGroup(reqVO.getGroupId());

            for (String word : reqVO.getWords()) {
                checkUnique(reqVO.getGroupId(), null, word);
            }

            list = reqVO.getWords().stream().filter(StringUtils::isNotBlank).map(word -> {
                CmsTagWordDO tagWord = new CmsTagWordDO();
                tagWord.setId(IdUtils.getSnowflakeId());
                tagWord.setGroupId(reqVO.getGroupId());
                tagWord.setOwner(group.getOwner());
                tagWord.setWord(word);
                tagWord.setSortFlag(SortUtils.getDefaultSortValue());
                return tagWord;
            }).toList();
            tagWordMapper.insertBatch(list);

            group.setWordTotal(group.getWordTotal() + list.size());
            tagWordGroupService.updateTagWordGroup(group);
        } finally {
            lock.unlock();
        }
        return list;
    }

    @Override
    public void updateTagWord(CmsTagWordSaveReqVO updateReqVO) {
        // 校验存在
        validateTagWordExists(updateReqVO.getId());
        checkUnique(updateReqVO.getGroupId(), updateReqVO.getId(), updateReqVO.getWord());
        // 更新
        CmsTagWordDO updateObj = BeanUtils.toBean(updateReqVO, CmsTagWordDO.class);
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
        if(wordDO == null){
            throw exception(TAG_WORD_NOT_EXISTS);
        }
        return wordDO;
    }

    @Override
    public List<CmsTagWordDO> getTagWords(List<Long> tagIds) {
        return tagWordMapper.selectByIds(tagIds);
    }

    @Override
    public PageResult<CmsTagWordDO> getTagWordPage(CmsTagWordPageReqVO pageReqVO) {
        return tagWordMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CmsTagWordDO> selectListBySiteId(Long siteId) {
        return tagWordMapper.selectList(CmsTagWordDO::getOwner, siteId);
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


    private void checkUnique(Long groupId, Long wordId, String word) {
        Long count = tagWordMapper.selectCount(new LambdaQueryWrapperX<CmsTagWordDO>()
                .eq(CmsTagWordDO::getGroupId, groupId)
                .ne(IdUtils.validate(wordId), CmsTagWordDO::getId, wordId)
                .eq(CmsTagWordDO::getWord, word));

        if (count > 0) {
            throw exception(TAG_WORD_WORD_EXISTS, word);
        }
    }

}