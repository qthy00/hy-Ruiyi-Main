package cn.iocoder.yudao.module.search.dal.mysql.log;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.search.dal.dataobject.log.SearchLogDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.search.controller.admin.log.vo.*;

/**
 * 搜索日志 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SearchLogMapper extends BaseMapperX<SearchLogDO> {

    default PageResult<SearchLogDO> selectPage(SearchLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SearchLogDO>()
                .eqIfPresent(SearchLogDO::getWord, reqVO.getWord())
                .eqIfPresent(SearchLogDO::getUserAgent, reqVO.getUserAgent())
                .eqIfPresent(SearchLogDO::getIp, reqVO.getIp())
                .eqIfPresent(SearchLogDO::getReferer, reqVO.getReferer())
                .eqIfPresent(SearchLogDO::getClientType, reqVO.getClientType())
                .eqIfPresent(SearchLogDO::getSource, reqVO.getSource())
                .eqIfPresent(SearchLogDO::getLocation, reqVO.getLocation())
                .betweenIfPresent(SearchLogDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SearchLogDO::getId));
    }

}