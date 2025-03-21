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
                .likeIfPresent(SearchLogDO::getWord, reqVO.getWord())
                .orderByDesc(SearchLogDO::getId));
    }

}