package cn.iocoder.yudao.module.cms.dal.mysql.words;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;

/**
 * 热词 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsHotWordMapper extends BaseMapperX<CmsHotWordDO> {

    default PageResult<CmsHotWordDO> selectPage(CmsHotWordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsHotWordDO>()
                .eqIfPresent(CmsHotWordDO::getOwner, reqVO.getOwner())
                .eqIfPresent(CmsHotWordDO::getGroupId, reqVO.getGroupId())
                .likeIfPresent(CmsHotWordDO::getWord, reqVO.getWord())
                .orderByDesc(CmsHotWordDO::getId));
    }

}