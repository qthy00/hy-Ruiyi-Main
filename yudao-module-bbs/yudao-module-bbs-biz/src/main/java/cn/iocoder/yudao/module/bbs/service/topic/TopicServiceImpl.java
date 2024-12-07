package cn.iocoder.yudao.module.bbs.service.topic;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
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

}