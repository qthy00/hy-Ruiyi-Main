package cn.iocoder.yudao.module.cms.dal.mysql.resource;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteStatServiceImpl;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.*;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * CMS资源 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsResourceMapper extends BaseMapperX<CmsResourceDO> {

    default PageResult<CmsResourceDO> selectPage(CmsResourcePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsResourceDO>()
                .eqIfPresent(CmsResourceDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsResourceDO::getResourceType, reqVO.getResourceType())
                .likeIfPresent(CmsResourceDO::getName, reqVO.getName())
                .eqIfPresent(CmsResourceDO::getCreator, reqVO.getCreator())
                .betweenIfPresent(CmsResourceDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsResourceDO::getId));
    }

    /**
     * 按资源类型分组统计数量
     *
     * @param siteId
     * @return
     */
    @Select("""
			<script>
			SELECT resource_type dataKey, COUNT(*) dataValue FROM cms_resource
			<if test=' siteId != null and siteId != 0 '> WHERE site_id = #{siteId}  </if>
			GROUP BY resource_type
			</script>
			""")
    List<SiteStatServiceImpl.SiteStatData> countResourceGroupByType(@Param("siteId") Long siteId);

    @Select("SELECT * FROM cms_resource WHERE identifier = #{md5} LIMIT 1")
    CmsResourceDO getResourceByMd5(@Param("md5") String md5);
}