package cn.iocoder.yudao.module.search.dal.mysql.stat;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.search.dal.dataobject.stat.SearchWordHourStatDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 搜索词小时统计数据 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SearchWordHourStatMapper extends BaseMapperX<SearchWordHourStatDO> {
}