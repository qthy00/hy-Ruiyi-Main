package cn.iocoder.yudao.module.cms.dal.mysql.subject;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:05
 */
@Mapper
public interface CmsSubjectMapper extends BaseMapperX<CmsSubjectDO> {

    default List<CmsSubjectDO> selectList(CmsSubjectReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<CmsSubjectDO>()
                .likeIfPresent(CmsSubjectDO::getName, reqVO.getName())
                .eqIfPresent(CmsSubjectDO::getIsDefault, reqVO.getIsDefault())
                .eqIfPresent(CmsSubjectDO::getSiteId, reqVO.getSiteId())
                .orderByDesc(CmsSubjectDO::getMyOrder));
    }

}