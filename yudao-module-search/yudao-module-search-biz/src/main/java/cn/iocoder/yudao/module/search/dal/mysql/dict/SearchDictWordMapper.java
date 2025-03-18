package cn.iocoder.yudao.module.search.dal.mysql.dict;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.search.dal.dataobject.dict.SearchDictWordDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.search.controller.admin.dict.vo.*;

/**
 * 自定义词词库 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SearchDictWordMapper extends BaseMapperX<SearchDictWordDO> {

    default PageResult<SearchDictWordDO> selectPage(SearchDictWordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SearchDictWordDO>()
                .eqIfPresent(SearchDictWordDO::getWordType, reqVO.getWordType())
                .eqIfPresent(SearchDictWordDO::getWord, reqVO.getWord())
                .betweenIfPresent(SearchDictWordDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(SearchDictWordDO::getRemark, reqVO.getRemark())
                .orderByDesc(SearchDictWordDO::getId));
    }

}