package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.MPJLambdaWrapperX;
import cn.iocoder.yudao.module.cms.dal.SortOrder;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteStatServiceImpl;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import org.apache.ibatis.annotations.*;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Map;

/**
 * 内容信息 Mapper
 *
 * @author Lilia
 */
@Mapper
@Primary
@Qualifier("cmsContentMapper")
public interface CmsContentMapper extends BaseMapperX<CmsContentDO> {

    default PageResult<CmsContentDO> selectPage(CmsContentPageReqVO reqVO) {
        MPJLambdaWrapperX<CmsContentDO> wrapper = new MPJLambdaWrapperX<CmsContentDO>()
                .selectAll(CmsContentDO.class)
                .eqIfPresent(CmsContentDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsContentDO::getContentType, reqVO.getContentType())
                .likeIfPresent(CmsContentDO::getTitle, reqVO.getTitle())
                .likeIfPresent(CmsContentDO::getSubTitle, reqVO.getSubTitle())
                .eqIfPresent(CmsContentDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CmsContentDO::getOriginal, reqVO.getOriginal())
                .betweenIfPresent(CmsContentDO::getCreateTime, reqVO.getCreateTime());

        List<SortOrder> orders = SortOrder.build(reqVO.getSorts());
        if (!CollUtil.isEmpty(orders)) {
            for (SortOrder order : orders) {
                SFunction<CmsContentDO, ?> func = CmsContentDO.getSFunction(order.getColumn());
                wrapper.orderBy(true, order.getDirection() == Sort.Direction.ASC, func);
            }
        } else {
            wrapper.orderByDesc(CmsContentDO::getTopFlag, CmsContentDO::getSortFlag,CmsContentDO::getId );
        }

        if(reqVO.getCatalogId() != null){
            wrapper.innerJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsContentDO::getId)
                    .eq(CmsContentAssignDO::getCategoryId, reqVO.getCatalogId())
                    .select(CmsContentAssignDO::getCategoryId);
        }

        return selectPage(reqVO, wrapper);
    }

    default List<CmsContentDO> selectByIdsWithCatalog(List<Long> ids) {
        return selectList(new MPJLambdaWrapperX<CmsContentDO>()
                .selectAll(CmsContentDO.class)
                .select(CmsContentAssignDO::getCategoryId)
                .in(CmsContentDO::getId, ids)
                .leftJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsContentDO::getId)
        );

    }



    /**
     * 按内容类型分组统计内容数量
     *
     * @param siteId 站点ID
     * @return 数据列表
     */
    @Select("""
			<script>
			SELECT content_type dataKey, COUNT(*) dataValue FROM cms_content
			<if test=' siteId != null and siteId != 0 '> WHERE site_id = #{siteId}  </if>
			GROUP BY content_type
			</script>
			""")
    List<SiteStatServiceImpl.SiteStatData> countContentGroupByType(@Param("siteId") Long siteId);


    @Delete("DELETE FROM ${tableName} WHERE id = #{id}")
    int customDeleteContent(@Param("tableName") String tableName, @Param("id") Long id);


    @Select("SELECT * FROM ${tableName} WHERE id = #{id}")
    Map<String, Object> customGetContent(@Param("tableName") String tableName, @Param("id") Long id);

    @Insert("INSERT INTO cms_uncertain_archiving (archived_id, source_table, archived_data) VALUES (#{dataId}, #{tableName}, #{jsonString})")
    void customInsertContent(@Param("dataId") Long dataId, @Param("tableName") String tableName, @Param("jsonString") String jsonString);


}