package cn.iocoder.yudao.module.cms.dal.mysql.customForm;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.customForm.vo.*;

/**
 * 自定义表单 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsCustomFormMapper extends BaseMapperX<CmsCustomFormDO> {

    default PageResult<CmsCustomFormDO> selectPage(CmsCustomFormPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsCustomFormDO>()
                .eqIfPresent(CmsCustomFormDO::getSiteId, reqVO.getSiteId())
                .likeIfPresent(CmsCustomFormDO::getName, reqVO.getName())
                .eqIfPresent(CmsCustomFormDO::getStatus, reqVO.getStatus())
                .orderByDesc(CmsCustomFormDO::getId));
    }

}