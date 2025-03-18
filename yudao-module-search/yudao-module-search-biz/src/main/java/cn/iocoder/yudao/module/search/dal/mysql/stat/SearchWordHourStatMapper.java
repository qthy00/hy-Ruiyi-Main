package cn.iocoder.yudao.module.search.dal.mysql.stat;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.search.dal.dataobject.stat.SearchWordHourStatDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.search.controller.admin.stat.vo.*;

/**
 * 搜索词小时统计数据 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SearchWordHourStatMapper extends BaseMapperX<SearchWordHourStatDO> {

    default PageResult<SearchWordHourStatDO> selectPage(SearchWordHourStatPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SearchWordHourStatDO>()
                .eqIfPresent(SearchWordHourStatDO::getHour, reqVO.getHour())
                .eqIfPresent(SearchWordHourStatDO::getWordId, reqVO.getWordId())
                .eqIfPresent(SearchWordHourStatDO::getWord, reqVO.getWord())
                .eqIfPresent(SearchWordHourStatDO::getSearchCount, reqVO.getSearchCount())
                .betweenIfPresent(SearchWordHourStatDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SearchWordHourStatDO::getId));
    }

}