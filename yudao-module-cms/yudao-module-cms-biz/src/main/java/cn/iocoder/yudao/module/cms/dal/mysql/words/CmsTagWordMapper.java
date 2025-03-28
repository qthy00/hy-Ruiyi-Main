package cn.iocoder.yudao.module.cms.dal.mysql.words;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;

/**
 * 标签词 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsTagWordMapper extends BaseMapperX<CmsTagWordDO> {

    default PageResult<CmsTagWordDO> selectPage(CmsTagWordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsTagWordDO>()
                .eqIfPresent(CmsTagWordDO::getOwner, reqVO.getOwner())
                .eqIfPresent(CmsTagWordDO::getGroupId, reqVO.getGroupId())
                .likeIfPresent(CmsTagWordDO::getWord, reqVO.getWord())
                .orderByAsc(CmsTagWordDO::getSortFlag));
    }

}