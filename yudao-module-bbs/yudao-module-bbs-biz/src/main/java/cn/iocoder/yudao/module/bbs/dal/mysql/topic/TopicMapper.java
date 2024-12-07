package cn.iocoder.yudao.module.bbs.dal.mysql.topic;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.bbs.dal.dataobject.topic.TopicDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.bbs.controller.admin.topic.vo.*;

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
                .eqIfPresent(TopicDO::getSort, reqVO.getSort())
                .betweenIfPresent(TopicDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TopicDO::getId));
    }

}