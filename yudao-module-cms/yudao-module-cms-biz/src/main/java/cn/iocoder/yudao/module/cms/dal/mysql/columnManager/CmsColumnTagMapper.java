package cn.iocoder.yudao.module.cms.dal.mysql.columnManager;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.CmsTagPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsColumnTagDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsTagDO;
import org.apache.ibatis.annotations.*;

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
public interface CmsColumnTagMapper extends BaseMapperX<CmsColumnTagDO> {

    void createColumnTag(Long tagId, Long columnId, Long siteId, Long tenantId);


    @Select("SELECT * FROM `cms_column_tag` WHERE `tag_id` = ${tagId}")
    List<CmsColumnTagDO> selectByTagId(@Param("tagId") Long tagId);

    @Select("SELECT * FROM `cms_column_tag` WHERE `column_id` = ${columnId} AND `tag_id` = ${tagId} LIMIT 1")
    CmsColumnTagDO selectOne (@Param("columnId") Long columnId, @Param("tagId") Long tagId);

    @Delete("DELETE FROM `cms_column_tag` WHERE `column_id` = ${columnId}")
    void deleteByColumnId(@Param("columnId") Long columnId);


}