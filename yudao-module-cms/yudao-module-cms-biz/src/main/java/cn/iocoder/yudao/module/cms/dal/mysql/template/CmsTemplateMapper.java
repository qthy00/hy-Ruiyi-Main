package cn.iocoder.yudao.module.cms.dal.mysql.template;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.template.CmsTemplateDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.template.vo.*;

/**
 * 模板管理 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsTemplateMapper extends BaseMapperX<CmsTemplateDO> {

    default PageResult<CmsTemplateDO> selectPage(CmsTemplatePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsTemplateDO>()
                .eqIfPresent(CmsTemplateDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsTemplateDO::getPublishPipeCode, reqVO.getPublishPipeCode())
                .eqIfPresent(CmsTemplateDO::getPath, reqVO.getPath())
                .eqIfPresent(CmsTemplateDO::getContent, reqVO.getContent())
                .eqIfPresent(CmsTemplateDO::getFilesize, reqVO.getFilesize())
                .betweenIfPresent(CmsTemplateDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(CmsTemplateDO::getRemark, reqVO.getRemark())
                .orderByDesc(CmsTemplateDO::getId));
    }

}