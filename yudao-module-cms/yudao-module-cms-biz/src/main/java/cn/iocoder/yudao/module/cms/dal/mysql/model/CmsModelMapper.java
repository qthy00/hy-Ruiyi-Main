package cn.iocoder.yudao.module.cms.dal.mysql.model;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.model.vo.*;
import org.apache.ibatis.annotations.Param;

/**
 * 内容模型 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsModelMapper extends BaseMapperX<CmsModelDO> {

    default PageResult<CmsModelDO> selectPage(CmsModelPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsModelDO>()
                .eqIfPresent(CmsModelDO::getOwnerId, reqVO.getOwnerId())
                .eqIfPresent(CmsModelDO::getOwnerType, reqVO.getOwnerType())
                .inIfPresent(CmsModelDO::getContentType, reqVO.getContentType())
                .likeIfPresent(CmsModelDO::getName, reqVO.getName())
                .likeIfPresent(CmsModelDO::getCode, reqVO.getCode())
                .orderByDesc(CmsModelDO::getId));
    }

    @Delete("DELETE FROM ${tableName} WHERE model_id = #{id}")
    void deleteMetaData(@Param("tableName") String tableName, @Param("id") Long id);


    default List<CmsModelDO> selectList(CmsModelPageReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<CmsModelDO>()
                .eqIfPresent(CmsModelDO::getOwnerId, reqVO.getOwnerId())
                .eqIfPresent(CmsModelDO::getOwnerType, reqVO.getOwnerType())
                .orderByDesc(CmsModelDO::getId));
    }
}