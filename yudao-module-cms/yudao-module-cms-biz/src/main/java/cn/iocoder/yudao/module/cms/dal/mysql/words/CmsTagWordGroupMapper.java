package cn.iocoder.yudao.module.cms.dal.mysql.words;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordGroupDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;

/**
 * 标签词组 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsTagWordGroupMapper extends BaseMapperX<CmsTagWordGroupDO> {

    default PageResult<CmsTagWordGroupDO> selectPage(CmsTagWordGroupPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsTagWordGroupDO>()
                .eqIfPresent(CmsTagWordGroupDO::getParentId, reqVO.getParentId())
                .likeIfPresent(CmsTagWordGroupDO::getName, reqVO.getName())
                .eqIfPresent(CmsTagWordGroupDO::getCode, reqVO.getCode())
                .eqIfPresent(CmsTagWordGroupDO::getLogo, reqVO.getLogo())
                .eqIfPresent(CmsTagWordGroupDO::getSortFlag, reqVO.getSortFlag())
                .betweenIfPresent(CmsTagWordGroupDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(CmsTagWordGroupDO::getRemark, reqVO.getRemark())
                .eqIfPresent(CmsTagWordGroupDO::getOwner, reqVO.getOwner())
                .eqIfPresent(CmsTagWordGroupDO::getWordTotal, reqVO.getWordTotal())
                .orderByDesc(CmsTagWordGroupDO::getId));
    }

}