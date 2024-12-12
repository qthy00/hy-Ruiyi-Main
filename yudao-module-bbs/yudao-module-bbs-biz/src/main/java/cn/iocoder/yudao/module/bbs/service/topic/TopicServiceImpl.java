package cn.iocoder.yudao.module.bbs.service.topic;

import cn.hutool.core.util.StrUtil;
import com.alibaba.druid.sql.ast.expr.SQLCaseExpr;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import cn.iocoder.yudao.module.bbs.controller.admin.topic.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.topic.TopicDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.bbs.dal.mysql.topic.TopicMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bbs.enums.ErrorCodeConstants.*;

/**
 * 论坛话题 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class TopicServiceImpl implements TopicService {

    @Resource
    private TopicMapper topicMapper;

    @Override
    public Long createTopic(TopicSaveReqVO createReqVO) {
        // 插入
        TopicDO topic = BeanUtils.toBean(createReqVO, TopicDO.class);
        topicMapper.insert(topic);
        // 返回
        return topic.getId();
    }

    @Override
    public void updateTopic(TopicSaveReqVO updateReqVO) {
        // 校验存在
        validateTopicExists(updateReqVO.getId());
        // 更新
        TopicDO updateObj = BeanUtils.toBean(updateReqVO, TopicDO.class);
        topicMapper.updateById(updateObj);
    }

    @Override
    public void deleteTopic(Long id) {
        // 校验存在
        validateTopicExists(id);
        // 删除
        topicMapper.deleteById(id);
    }

    private void validateTopicExists(Long id) {
        if (topicMapper.selectById(id) == null) {
            throw exception(TOPIC_NOT_EXISTS);
        }
    }

    @Override
    public TopicDO getTopic(Long id) {
        return topicMapper.selectById(id);
    }

    @Override
    public PageResult<TopicDO> getTopicPage(TopicPageReqVO pageReqVO) {
        return topicMapper.selectPage(pageReqVO);
    }

    @Override
    public List<TopicDO> getListByIds(Collection<String> ids) {
        Set<Long> idSet = new HashSet<>();
        ids.forEach(item -> {
            if (StrUtil.isNotEmpty(item)) {
                // 将分隔后的字符串数组转化为 Long 类型的集合，并添加到 idSet 中，自动去重
                Set<Long> splitIds = Arrays.stream(item.split(","))
                        .filter(StrUtil::isNotEmpty)
                        .map(Long::parseLong)  // 转换为 Long 类型
                        .collect(Collectors.toSet());
                idSet.addAll(splitIds);  // 将转换后的 ids 添加到 idSet，保持唯一性
            }
        });
        return topicMapper.selectListByIds(idSet);
    }

    @Override
    public TopicDO getTopicByName(String topic) {
        return topicMapper.selectOne(TopicDO::getTopic, topic);
    }

    @Override
    public List<TopicDO> getTopicListTop(String keyword) {
        return topicMapper.selectListForTop10(keyword);
    }

    @Override
    public void updateTopicPostCount(Long id) {
        topicMapper.incrementPostCount(id);
    }

}