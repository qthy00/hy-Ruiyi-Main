package cn.iocoder.yudao.module.cms.dal.mysql.content.threeD;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.threeD.Cms3dModelDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 三维模型 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cms3dModelMapper")
public interface Cms3dModelMapper extends BaseMapperX<Cms3dModelDO> {


}