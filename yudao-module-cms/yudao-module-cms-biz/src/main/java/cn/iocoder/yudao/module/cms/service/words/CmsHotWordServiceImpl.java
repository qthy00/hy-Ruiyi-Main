package cn.iocoder.yudao.module.cms.service.words;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordGroupDO;
import cn.iocoder.yudao.module.cms.dal.redis.HotWordMonitoredDAO;
import cn.iocoder.yudao.module.cms.enums.WordConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsHotWordMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 热词 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsHotWordServiceImpl implements CmsHotWordService {
    @Resource
    private RedissonClient redissonClient;

    @Resource
    private CmsHotWordMapper hotWordMapper;

    @Resource
    private CmsHotWordGroupService hotWordGroupService;

    @Resource
    private HotWordMonitoredDAO hotWordCache;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createHotWord(CmsHotWordSaveReqVO createReqVO) {
        CmsHotWordDO hotWord = BeanUtils.toBean(createReqVO, CmsHotWordDO.class);
        RLock lock = redissonClient.getLock("HotWord");
        lock.lock();
        try {
            checkUnique(createReqVO.getGroupId(), null, createReqVO.getWord());
            CmsHotWordGroupDO group = hotWordGroupService.getHotWordGroup(createReqVO.getGroupId());
            hotWord.setOwner(group.getOwner());
            hotWordMapper.insert(hotWord);
            group.setWordTotal(group.getWordTotal() + 1);
            hotWordGroupService.updateHotWordGroup(group);
        } finally {
            lock.unlock();
        }
        // 返回
        return hotWord.getId();
    }

    @Override
    public void createHotWord(CmsHotWordDO createReqVO) {
        hotWordMapper.insert(createReqVO);
    }

    @Override
    public void updateHotWord(CmsHotWordSaveReqVO updateReqVO) {
        // 校验存在
        validateHotWordExists(updateReqVO.getId());
        checkUnique(updateReqVO.getGroupId(), updateReqVO.getId(), updateReqVO.getWord());
        // 更新
        CmsHotWordDO updateObj = BeanUtils.toBean(updateReqVO, CmsHotWordDO.class);
        hotWordMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteHotWord(List<Long> ids) {
        RLock lock = redissonClient.getLock("HotWord");
        lock.lock();
        try {
            List<CmsHotWordDO> hotWords = hotWordMapper.selectList(new LambdaQueryWrapperX<CmsHotWordDO>()
                    .in(CmsHotWordDO::getId, ids));
            Map<Long, Integer> groupWordDecrease = new HashMap<>();
            hotWords.forEach(hot -> {
                groupWordDecrease.put(hot.getGroupId(), groupWordDecrease.getOrDefault(hot.getGroupId(), 0) + 1);
            });
            hotWordMapper.deleteByIds(ids);
            groupWordDecrease.forEach((groupId, wordTotal) -> {
                CmsHotWordGroupDO group = hotWordGroupService.getHotWordGroup(groupId);
                group.setWordTotal(group.getWordTotal() - wordTotal);
                hotWordGroupService.updateHotWordGroup(group);
            });
        } finally {
            lock.unlock();
        }
    }

    private void validateHotWordExists(Long id) {
        if (hotWordMapper.selectById(id) == null) {
            throw exception(HOT_WORD_NOT_EXISTS);
        }
    }

    @Override
    public CmsHotWordDO getHotWord(Long id) {
        CmsHotWordDO wordDO = hotWordMapper.selectById(id);
        if(wordDO == null){
            throw exception(HOT_WORD_NOT_EXISTS);
        }
        return wordDO;
    }

    @Override
    public PageResult<CmsHotWordDO> getHotWordPage(CmsHotWordPageReqVO pageReqVO) {
        return hotWordMapper.selectPage(pageReqVO);
    }

    @Override
    public String replaceHotWords(String text, String owner, Set<String> groupCodes, String target, String replacementTemplate) {
        if (CollUtil.isEmpty(groupCodes)) {
            return text;
        }
        if (StringUtils.isEmpty(replacementTemplate)) {
            replacementTemplate = WordConstants.HOT_WORD_REPLACEMENT;
        }
        for (String groupCode : groupCodes) {
            Map<String, HotWordMonitoredDAO.HotWordCache> hotWords = this.getHotWords(owner, groupCode);
            for (Map.Entry<String, HotWordMonitoredDAO.HotWordCache> e : hotWords.entrySet()) {
                if (StringUtils.isEmpty(target)) {
                    target = e.getValue().getTarget();
                }
                String replacement = StrUtils.messageFormat(replacementTemplate, e.getValue().getUrl(),
                        e.getValue().getWord(), target);
                text = StrUtils.replaceEx(text, e.getKey(), replacement);
            }
        }
        return text;
    }

    @Override
    public List<CmsHotWordDO> selectListBySiteId(Long siteId) {
        return hotWordMapper.selectList(CmsHotWordDO::getOwner, siteId);
    }

    @Override
    public long selectCountByOwner(Long siteId) {
        return hotWordMapper.selectCount(CmsHotWordDO::getOwner, siteId);
    }

    @Override
    public void deleteByQuery(LambdaQueryWrapper<CmsHotWordDO> wrapper) {
        hotWordMapper.delete(wrapper);
    }

    @Override
    public Map<String, HotWordMonitoredDAO.HotWordCache> getHotWords(String owner, String groupCode) {
        return this.hotWordCache.get(groupCode, owner);
    }

    private void checkUnique(Long groupId, Long wordId, String word) {
        Long count = hotWordMapper.selectCount(new LambdaQueryWrapperX<CmsHotWordDO>()
                .eq(CmsHotWordDO::getGroupId, groupId)
                .ne(IdUtils.validate(wordId), CmsHotWordDO::getId, wordId)
                .eq(CmsHotWordDO::getWord, word));

        if (count > 0) {
            throw exception(HOT_WORD_WORD_EXISTS, word);
        }
    }

}