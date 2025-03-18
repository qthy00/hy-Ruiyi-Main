package cn.iocoder.yudao.module.search.dal.mysql.word;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.search.dal.dataobject.word.SearchWordDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.search.controller.admin.word.vo.*;

/**
 * 搜索词统计 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SearchWordMapper extends BaseMapperX<SearchWordDO> {

    default PageResult<SearchWordDO> selectPage(SearchWordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SearchWordDO>()
                .eqIfPresent(SearchWordDO::getWord, reqVO.getWord())
                .eqIfPresent(SearchWordDO::getSearchTotal, reqVO.getSearchTotal())
                .eqIfPresent(SearchWordDO::getTopFlag, reqVO.getTopFlag())
                .betweenIfPresent(SearchWordDO::getTopDate, reqVO.getTopDate())
                .eqIfPresent(SearchWordDO::getSource, reqVO.getSource())
                .betweenIfPresent(SearchWordDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(SearchWordDO::getRemark, reqVO.getRemark())
                .orderByDesc(SearchWordDO::getId));
    }

}