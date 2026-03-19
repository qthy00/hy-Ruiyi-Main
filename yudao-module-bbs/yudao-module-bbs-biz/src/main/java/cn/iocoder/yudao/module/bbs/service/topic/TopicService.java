package cn.iocoder.yudao.module.bbs.service.topic;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.bbs.controller.admin.topic.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.topic.TopicDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 论坛话题 Service 接口
 *
 * @author Lilia
 */
public interface TopicService {

    /**
     * 创建论坛话题
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTopic(@Valid TopicSaveReqVO createReqVO);

    /**
     * 更新论坛话题
     *
     * @param updateReqVO 更新信息
     */
    void updateTopic(@Valid TopicSaveReqVO updateReqVO);

    /**
     * 删除论坛话题
     *
     * @param id 编号
     */
    void deleteTopic(Long id);

    /**
     * 获得论坛话题
     *
     * @param id 编号
     * @return 论坛话题
     */
    TopicDO getTopic(Long id);

    /**
     * 获得论坛话题分页
     *
     * @param pageReqVO 分页查询
     * @return 论坛话题分页
     */
    PageResult<TopicDO> getTopicPage(TopicPageReqVO pageReqVO);

    List<TopicDO> getListByIds(Collection<String> ids);

    TopicDO getTopicByName(String topic);

    List<TopicDO> getTopicListTop(String keyword);

    void updateTopicPostCount(Long id);
}