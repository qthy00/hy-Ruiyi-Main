package cn.iocoder.yudao.module.cms.dal.mysql.modelrecord;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.modelrecord.ModelRecordDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.modelrecord.vo.*;

/**
 * 信息内容数据表记录 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface ModelRecordMapper extends BaseMapperX<ModelRecordDO> {

    default PageResult<ModelRecordDO> selectPage(ModelRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ModelRecordDO>()
                .eqIfPresent(ModelRecordDO::getType, reqVO.getType())
                .likeIfPresent(ModelRecordDO::getBname, reqVO.getBname())
                .likeIfPresent(ModelRecordDO::getName, reqVO.getName())
                .eqIfPresent(ModelRecordDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ModelRecordDO::getCreateTime, reqVO.getCreateTime())
                .betweenIfPresent(ModelRecordDO::getDeletedTime, reqVO.getDeletedTime())
                .orderByDesc(ModelRecordDO::getId));
    }

}