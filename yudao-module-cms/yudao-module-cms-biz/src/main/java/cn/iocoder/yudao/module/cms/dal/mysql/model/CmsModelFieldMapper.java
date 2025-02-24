package cn.iocoder.yudao.module.cms.dal.mysql.model;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.admin.model.vo.CmsModelFieldPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelFieldDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 内容模型字段 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsModelFieldMapper extends BaseMapperX<CmsModelFieldDO> {

    default List<CmsModelFieldDO> selectListByModelId(Long modelId) {
        return selectList(new LambdaQueryWrapperX<CmsModelFieldDO>()
                .eq(CmsModelFieldDO::getModelId, modelId)
                .orderByAsc(CmsModelFieldDO::getSortFlag)
                .orderByAsc(CmsModelFieldDO::getId));
    }




    default int deleteByModelId(Long modelId) {
        return delete(CmsModelFieldDO::getModelId, modelId);
    }

    default PageResult<CmsModelFieldDO> selectPage(CmsModelFieldPageReqVO pageReqVO){
        return selectPage(pageReqVO, new LambdaQueryWrapperX<CmsModelFieldDO>()
                .eq(CmsModelFieldDO::getModelId, pageReqVO.getModelId())
                .likeIfPresent(CmsModelFieldDO::getName, pageReqVO.getName())
                .likeIfPresent(CmsModelFieldDO::getCode, pageReqVO.getCode())
                .orderByAsc(CmsModelFieldDO::getSortFlag)
                .orderByAsc(CmsModelFieldDO::getId));
    }
}
