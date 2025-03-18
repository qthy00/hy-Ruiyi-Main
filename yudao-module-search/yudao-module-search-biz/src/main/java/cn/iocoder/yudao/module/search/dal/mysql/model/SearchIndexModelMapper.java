package cn.iocoder.yudao.module.search.dal.mysql.model;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.search.dal.dataobject.model.SearchIndexModelDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.search.controller.admin.model.vo.*;

/**
 * 索引模型 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SearchIndexModelMapper extends BaseMapperX<SearchIndexModelDO> {

    default PageResult<SearchIndexModelDO> selectPage(SearchIndexModelPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SearchIndexModelDO>()
                .likeIfPresent(SearchIndexModelDO::getName, reqVO.getName())
                .eqIfPresent(SearchIndexModelDO::getCode, reqVO.getCode())
                .betweenIfPresent(SearchIndexModelDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(SearchIndexModelDO::getRemark, reqVO.getRemark())
                .orderByDesc(SearchIndexModelDO::getId));
    }

}