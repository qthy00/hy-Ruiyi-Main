package cn.iocoder.yudao.module.cms.dal.mysql.columnSetup;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnSetup.ColumnSetupDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.columnSetup.vo.*;

/**
 * 栏目设置  Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface ColumnSetupMapper extends BaseMapperX<ColumnSetupDO> {

    default PageResult<ColumnSetupDO> selectPage(ColumnSetupPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ColumnSetupDO>()
                .likeIfPresent(ColumnSetupDO::getClassName, reqVO.getClassName())
                .eqIfPresent(ColumnSetupDO::getClassImage, reqVO.getClassImage())
                .likeIfPresent(ColumnSetupDO::getIntroduction, reqVO.getIntroduction())
                .likeIfPresent(ColumnSetupDO::getClassPageKey, reqVO.getClassPageKey())
                .eqIfPresent(ColumnSetupDO::getModelId, reqVO.getModelId())
                .eqIfPresent(ColumnSetupDO::getListTempId, reqVO.getListTempId())
                .eqIfPresent(ColumnSetupDO::getContentTempId, reqVO.getContentTempId())
                .eqIfPresent(ColumnSetupDO::getOnclick, reqVO.getOnclick())
                .eqIfPresent(ColumnSetupDO::getClassUrl, reqVO.getClassUrl())
                .eqIfPresent(ColumnSetupDO::getMaxNum, reqVO.getMaxNum())
                .eqIfPresent(ColumnSetupDO::getMyOrder, reqVO.getMyOrder())
                .eqIfPresent(ColumnSetupDO::getIsOpenComment, reqVO.getIsOpenComment())
                .eqIfPresent(ColumnSetupDO::getIsOpenContribute, reqVO.getIsOpenContribute())
                .eqIfPresent(ColumnSetupDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ColumnSetupDO::getCreator, reqVO.getCreator())
                .betweenIfPresent(ColumnSetupDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(ColumnSetupDO::getUpdater, reqVO.getUpdater())
                .betweenIfPresent(ColumnSetupDO::getUpdateTime, reqVO.getUpdateTime())
                .eqIfPresent(ColumnSetupDO::getParentId, reqVO.getParentId())
                .eqIfPresent(ColumnSetupDO::getParentList, reqVO.getParentList())
                .eqIfPresent(ColumnSetupDO::getSonList, reqVO.getSonList())
                .eqIfPresent(ColumnSetupDO::getIsChecked, reqVO.getIsChecked())
                .likeIfPresent(ColumnSetupDO::getClassAliasName, reqVO.getClassAliasName())
                .orderByDesc(ColumnSetupDO::getId));
    }

}