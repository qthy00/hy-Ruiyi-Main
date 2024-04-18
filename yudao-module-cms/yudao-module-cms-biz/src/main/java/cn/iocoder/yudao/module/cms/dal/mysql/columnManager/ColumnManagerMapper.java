package cn.iocoder.yudao.module.cms.dal.mysql.columnManager;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.ColumnManagerDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.*;

/**
 * 栏目管理 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ColumnManagerMapper extends BaseMapperX<ColumnManagerDO> {

    default List<ColumnManagerDO> selectList(ColumnManagerListReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<ColumnManagerDO>()
                .eqIfPresent(ColumnManagerDO::getSiteId, reqVO.getSiteId())
                .likeIfPresent(ColumnManagerDO::getName, reqVO.getName())
                .eqIfPresent(ColumnManagerDO::getIsLast, reqVO.getIsLast())
                .eqIfPresent(ColumnManagerDO::getIsChecked, reqVO.getIsChecked())
                .eqIfPresent(ColumnManagerDO::getIsOpenComment, reqVO.getIsOpenComment())
                .eqIfPresent(ColumnManagerDO::getIsOpenContribute, reqVO.getIsOpenContribute())
                .eqIfPresent(ColumnManagerDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ColumnManagerDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ColumnManagerDO::getId));
    }

	default ColumnManagerDO selectByParentIdAndClassName(Long parentId, String className) {
	    return selectOne(ColumnManagerDO::getParentId, parentId, ColumnManagerDO::getName, className);
	}

    default Long selectCountByParentId(Long parentId) {
        return selectCount(ColumnManagerDO::getParentId, parentId);
    }

}