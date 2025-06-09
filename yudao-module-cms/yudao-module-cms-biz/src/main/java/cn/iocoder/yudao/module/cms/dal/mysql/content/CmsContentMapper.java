package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.MPJLambdaWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.contentRela.vo.CmsContentRelaPageReqVO;
import cn.iocoder.yudao.module.cms.dal.SortOrder;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteStatServiceImpl;
import cn.iocoder.yudao.module.cms.service.userPreference.IncludeChildContentPreference;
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
                .eqIfPresent(CmsContentDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsContentDO::getCatalogId, reqVO.getCatalogId())
                .eqIfPresent(CmsContentDO::getContentType, reqVO.getContentType())
                .likeIfPresent(CmsContentDO::getTitle, reqVO.getTitle())
                .likeIfPresent(CmsContentDO::getSubTitle, reqVO.getSubTitle())
                .eqIfPresent(CmsContentDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CmsContentDO::getOriginal, reqVO.getOriginal())
                .betweenIfPresent(CmsContentDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsContentDO::getId);

        boolean includeChild = IncludeChildContentPreference.getValue(reqVO.getUserId());
        if (includeChild) {
            wrapper.like(CmsContentDO::getCatalogAncestors, reqVO.getCatalogAncestors());
        } else {
            wrapper.eq(CmsContentDO::getCatalogId, reqVO.getCatalogId());
        }

        List<SortOrder> orders = SortOrder.build(reqVO.getSorts());
        if (!CollUtil.isEmpty(orders)) {
            for (SortOrder order : orders) {
                SFunction<CmsContentDO, ?> func = CmsContentDO.getSFunction(order.getColumn());
                wrapper.orderBy(true, order.getDirection() == Sort.Direction.ASC, func);
            }
        } else {
            wrapper.orderByDesc(CmsContentDO::getTopFlag).orderByDesc(CmsContentDO::getSortFlag);
        }

        if(reqVO.getCatalogId() != null){
            wrapper.leftJoin(CmsQuestionAssignDO.class, CmsQuestionAssignDO::getInfoId, CmsContentDO::getId);
        }

        return selectPage(reqVO, wrapper);
    }


    default PageResult<CmsContentDO> selectPageWithRela(CmsContentRelaPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsContentDO>()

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

    @Select("SELECT c.* FROM cms_content c LEFT JOIN cms_info_exam_assign j ON c.id = j.info_id WHERE c.content_type='question' AND j.info_id IS NULL;")
    List<CmsContentDO> getUnclassification();
}