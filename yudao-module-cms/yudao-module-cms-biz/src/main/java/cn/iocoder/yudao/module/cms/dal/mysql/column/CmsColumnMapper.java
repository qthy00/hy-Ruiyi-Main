package cn.iocoder.yudao.module.cms.dal.mysql.column;

import java.util.*;
import java.util.stream.Collectors;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.*;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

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
                .eqIfPresent(CmsColumnDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(CmsColumnDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(CmsColumnDO::getParentId)
                .orderByAsc(CmsColumnDO::getMyOrder));

    }

    default Long selectCountByParentId(Long parentId) {
        return selectCount(CmsColumnDO::getParentId, parentId);
    }

    default Collection<Long> selectSonList(Long parentId){
        return selectList(CmsColumnDO::getParentId, parentId)
                .stream()
                .map(CmsColumnDO::getId)
                .collect(Collectors.toList());
    }

    default CmsColumnDO selectByColumnName(String name, Long parentId){
        List<CmsColumnDO> selectList = selectList(new LambdaQueryWrapperX<CmsColumnDO>()
                .eq(CmsColumnDO::getName, name)
                .eq(CmsColumnDO::getParentId, parentId));
        return !selectList.isEmpty() ? selectList.get(0) : null;
    }

    default List<CmsColumnDO> selectListByStatus(Integer status){
        return selectList(CmsColumnDO::getStatus, status);
    };

    @Select("SELECT MAX(id) FROM cms_column_category where site_id = #{siteId} ")
    Long selectLastId(@Param("siteId") Long siteId);
}