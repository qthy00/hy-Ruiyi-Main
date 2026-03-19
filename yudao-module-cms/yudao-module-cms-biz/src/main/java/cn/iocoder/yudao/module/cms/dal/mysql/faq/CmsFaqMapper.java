package cn.iocoder.yudao.module.cms.dal.mysql.faq;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.faq.CmsFaqDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.faq.vo.*;

/**
 * 常见问题 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsFaqMapper extends BaseMapperX<CmsFaqDO> {

    default PageResult<CmsFaqDO> selectPage(CmsFaqPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsFaqDO>()
                .eqIfPresent(CmsFaqDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsFaqDO::getStatus, reqVO.getStatus())
                .likeIfPresent(CmsFaqDO::getQuestion, reqVO.getQuestion())
                .eqIfPresent(CmsFaqDO::getCategory, reqVO.getCategory())
                .orderByDesc(CmsFaqDO::getId));
    }

}