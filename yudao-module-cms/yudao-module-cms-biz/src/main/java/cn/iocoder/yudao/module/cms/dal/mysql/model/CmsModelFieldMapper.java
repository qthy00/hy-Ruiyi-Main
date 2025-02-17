package cn.iocoder.yudao.module.cms.dal.mysql.modelfield;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.modelfield.CmsModelFieldDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 内容模型字段 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsModelFieldMapper extends BaseMapperX<CmsModelFieldDO> {

    default List<CmsModelFieldDO> selectListByModelId(Long modelId) {
        return selectList(CmsModelFieldDO::getModelId, modelId);
    }

    default int deleteByModelId(Long modelId) {
        return delete(CmsModelFieldDO::getModelId, modelId);
    }

}