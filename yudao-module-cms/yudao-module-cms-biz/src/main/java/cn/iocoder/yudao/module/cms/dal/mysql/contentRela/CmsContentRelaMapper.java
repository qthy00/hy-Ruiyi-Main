package cn.iocoder.yudao.module.cms.dal.mysql.contentRela;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.contentRela.CmsContentRelaDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.contentRela.vo.*;

/**
 * 相关内容 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsContentRelaMapper extends BaseMapperX<CmsContentRelaDO> {

    default PageResult<CmsContentRelaDO> selectPage(CmsContentRelaPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsContentRelaDO>()
                .eqIfPresent(CmsContentRelaDO::getContentId, reqVO.getContentId())
                .orderByDesc(CmsContentRelaDO::getId));
    }


}