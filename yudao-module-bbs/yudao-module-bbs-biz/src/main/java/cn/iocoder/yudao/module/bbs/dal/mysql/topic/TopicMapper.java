package cn.iocoder.yudao.module.bbs.dal.mysql.topic;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.bbs.dal.dataobject.topic.TopicDO;
import cn.iocoder.yudao.module.bbs.enums.ForumStatusEnum;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.bbs.controller.admin.topic.vo.*;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 论坛话题 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface TopicMapper extends BaseMapperX<TopicDO> {

    default PageResult<TopicDO> selectPage(TopicPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TopicDO>()
                .eqIfPresent(TopicDO::getTopic, reqVO.getTopic())
                .betweenIfPresent(TopicDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TopicDO::getId));
    }

    default List<TopicDO> selectListByIds(Set<Long> idSet){
        return selectList(new LambdaQueryWrapperX<TopicDO>().in(TopicDO::getId, idSet));
    }

    default List<TopicDO> selectListForTop10(String keyword){
        Page<TopicDO> page = new Page<>(1, 20);
        return selectPage(page, new LambdaQueryWrapperX<TopicDO>()
                .likeIfPresent(TopicDO::getTopic, keyword)
                .orderByDesc(TopicDO::getSort, TopicDO::getViewCount))
                .getRecords();
    }

    @Update("UPDATE `bbs_topic` SET `post_count` = `post_count` + 1 WHERE `id` = #{id}")
    void incrementPostCount(@Param("id") Long id);

    @Update("UPDATE `bbs_topic` SET `post_count` = `post_count` - 1 WHERE `id` = #{id}")
    void decrementPostCount(@Param("id") Long id);

    @Update("UPDATE `bbs_topic` SET `view_count` = `view_count` + 1 WHERE `id` = #{id}")
    void incrementViewCount(Long id);

    @Update("UPDATE `bbs_topic` SET `view_count` = `view_count` - 1 WHERE `id` = #{id}")
    void decrementViewCount(Long id);
}