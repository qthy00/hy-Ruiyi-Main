package cn.iocoder.yudao.module.cms.dal.mysql.column;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.CmsColumnListReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

/**
 * @author 好游-叶福东
 * @date 2024年04月16日 16:33
 *
 *  代码说明：
 *      1.操作对应数据表的方法
 *      2.
 */
@Mapper
public interface CmsColumnMapper extends BaseMapperX<CmsColumnDO> {

    default List<CmsColumnDO> selectList(CmsColumnListReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<CmsColumnDO>()
                .eqIfPresent(CmsColumnDO::getSiteId, reqVO.getSiteId())
                .likeIfPresent(CmsColumnDO::getName, reqVO.getName())
                .eqIfPresent(CmsColumnDO::getIsLast, reqVO.getIsLast())
                .eqIfPresent(CmsColumnDO::getIsChecked, reqVO.getIsChecked())
                .eqIfPresent(CmsColumnDO::getIsOpenComment, reqVO.getIsOpenComment())
                .eqIfPresent(CmsColumnDO::getIsOpenContribute, reqVO.getIsOpenContribute())
                .eqIfPresent(CmsColumnDO::getVisibleFlag , reqVO.getVisibleFlag())
                .eqIfPresent(CmsColumnDO::getTagIgnore , reqVO.getTagIgnore())
                .betweenIfPresent(CmsColumnDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(CmsColumnDO::getMyOrder));

    }

    @Select("SELECT MAX(id) FROM cms_column_category where site_id = #{siteId} ")
    Long selectLastId(@Param("siteId") Long siteId);

    void updateContentCount(@Param("catalogIds") Set<Long> catalogIds, @Param("delta") int delta);


    void updateBatchSetting(@Param("catalogIds") List<Long> catalogIds,
                            @Param("visible") Boolean visible,
                            @Param("tagIgnore") Boolean tagIgnore,
                            @Param("staticFlag") Boolean staticFlag,
                            @Param("isLast") Boolean isLast,
                            @Param("catalogType") String catalogType
                            );
}