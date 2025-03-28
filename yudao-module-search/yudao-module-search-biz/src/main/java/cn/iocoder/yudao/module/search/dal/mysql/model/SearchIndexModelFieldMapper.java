package cn.iocoder.yudao.module.search.dal.mysql.model;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.search.dal.dataobject.model.SearchIndexModelFieldDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.search.controller.admin.model.vo.*;

/**
 * 索引模型字段 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SearchIndexModelFieldMapper extends BaseMapperX<SearchIndexModelFieldDO> {

    default PageResult<SearchIndexModelFieldDO> selectPage(SearchIndexModelFieldPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SearchIndexModelFieldDO>()
                .eqIfPresent(SearchIndexModelFieldDO::getModelId, reqVO.getModelId())
                .eqIfPresent(SearchIndexModelFieldDO::getFieldLabel, reqVO.getFieldLabel())
                .likeIfPresent(SearchIndexModelFieldDO::getFieldName, reqVO.getFieldName())
                .eqIfPresent(SearchIndexModelFieldDO::getPrimaryKey, reqVO.getPrimaryKey())
                .eqIfPresent(SearchIndexModelFieldDO::getFieldType, reqVO.getFieldType())
                .betweenIfPresent(SearchIndexModelFieldDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(SearchIndexModelFieldDO::getRemark, reqVO.getRemark())
                .orderByDesc(SearchIndexModelFieldDO::getId));
    }

}