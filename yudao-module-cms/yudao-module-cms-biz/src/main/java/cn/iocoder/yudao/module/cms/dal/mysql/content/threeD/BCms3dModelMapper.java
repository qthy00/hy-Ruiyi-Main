package cn.iocoder.yudao.module.cms.dal.mysql.content.threeD;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.threeD.BCms3dModelDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 三维模型 备份 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("bCms3dModelMapper")
public interface BCms3dModelMapper extends BaseMapperX<BCms3dModelDO> {


}