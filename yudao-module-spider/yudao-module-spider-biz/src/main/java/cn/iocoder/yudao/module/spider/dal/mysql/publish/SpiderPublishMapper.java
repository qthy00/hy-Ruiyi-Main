package cn.iocoder.yudao.module.spider.dal.mysql.publish;

import java.util.*;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.spider.dal.dataobject.publish.SpiderPublishDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.spider.controller.admin.publish.vo.*;

/**
 * 发布规则 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface SpiderPublishMapper extends BaseMapperX<SpiderPublishDO> {

    default PageResult<SpiderPublishDO> selectPage(SpiderPublishPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SpiderPublishDO>()
                .betweenIfPresent(SpiderPublishDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(SpiderPublishDO::getTaskIds, reqVO.getTaskIds())
                .likeIfPresent(SpiderPublishDO::getName, reqVO.getName())
                .eqIfPresent(SpiderPublishDO::getModel, reqVO.getModel())
                .eqIfPresent(SpiderPublishDO::getDefaultDb, reqVO.getDefaultDb())
                .eqIfPresent(SpiderPublishDO::getStatus, reqVO.getStatus())
                .eqIfPresent(SpiderPublishDO::getProperties, reqVO.getProperties())
                .eqIfPresent(SpiderPublishDO::getDataSourceConfigId, reqVO.getDataSourceConfigId())
                .likeIfPresent(SpiderPublishDO::getTableName, reqVO.getTableName())
                .eqIfPresent(SpiderPublishDO::getFileType, reqVO.getFileType())
                .orderByDesc(SpiderPublishDO::getId));
    }


    default List<SpiderPublishDO> selectListByStatus(Integer status){
        return selectList(SpiderPublishDO::getStatus, status);
    };
}