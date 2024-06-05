package cn.iocoder.yudao.module.cms.dal.mysql.columnManager;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsColumnInfoTagDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsColumnTagDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:05
 **/

/**
 * 科目 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsColumnInfoTagMapper extends BaseMapperX<CmsColumnInfoTagDO> {



    @Delete("delete from cms_column_info_tag " +
            "where info_id = #{id}" +
            " and site_id = #{siteId} " +
            "and table_name = #{tableName}")
    void deleteByInfoId(@Param("id") Long id,
                        @Param("siteId") Long siteId,
                        @Param("tableName") String tableName);

}