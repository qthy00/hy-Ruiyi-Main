package cn.iocoder.yudao.module.cms.dal.mysql.content;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentOpLogDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;

/**
 * 内容操作记录 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsContentOpLogMapper extends BaseMapperX<CmsContentOpLogDO> {

    default PageResult<CmsContentOpLogDO> selectPage(CmsContentOpLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsContentOpLogDO>()
                .eqIfPresent(CmsContentOpLogDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsContentOpLogDO::getContentId, reqVO.getContentId())
                .eqIfPresent(CmsContentOpLogDO::getType, reqVO.getType())
                .eqIfPresent(CmsContentOpLogDO::getDetails, reqVO.getDetails())
                .eqIfPresent(CmsContentOpLogDO::getOperatorType, reqVO.getOperatorType())
                .betweenIfPresent(CmsContentOpLogDO::getLogTime, reqVO.getLogTime())
                .orderByDesc(CmsContentOpLogDO::getId));
    }

}