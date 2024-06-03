package cn.iocoder.yudao.module.cms.dal.mysql.columnManager;

import java.util.*;
import java.util.stream.Collectors;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsTagDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.ColumnManagerDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.*;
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
                .orderByAsc(ColumnManagerDO::getParentId)
                .orderByAsc(ColumnManagerDO::getMyOrder));

    }

    default Long selectCountByParentId(Long parentId) {
        return selectCount(ColumnManagerDO::getParentId, parentId);
    }

    default Collection<Long> selectSonList(Long parentId){
        return selectList(ColumnManagerDO::getParentId, parentId)
                .stream()
                .map(ColumnManagerDO::getId)
                .collect(Collectors.toList());
    }

    default ColumnManagerDO selectByColumnName(String name, Long parentId){
        List<ColumnManagerDO> selectList = selectList(new LambdaQueryWrapperX<ColumnManagerDO>()
                .eq(ColumnManagerDO::getName, name)
                .eq(ColumnManagerDO::getParentId, parentId));
        return !selectList.isEmpty() ? selectList.get(0) : null;
    }

}