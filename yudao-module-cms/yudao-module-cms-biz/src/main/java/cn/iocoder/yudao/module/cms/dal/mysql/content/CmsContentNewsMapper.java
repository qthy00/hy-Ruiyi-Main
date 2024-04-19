package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentNewsDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 软件类资讯表 - 正常信息 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface CmsContentNewsMapper extends BaseMapperX<CmsContentNewsDO> {

    default PageResult<CmsContentNewsDO> selectPage(CmsContentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsContentNewsDO>()
                .eqIfPresent(CmsContentNewsDO::getClassId, reqVO.getClassId())
                .eqIfPresent(CmsContentNewsDO::getInfoOriginal, reqVO.getInfoOriginal())
                .likeIfPresent(CmsContentNewsDO::getTitle, reqVO.getTitle())
                .likeIfPresent(CmsContentNewsDO::getTitleSub, reqVO.getTitleSub())
                .likeIfPresent(CmsContentNewsDO::getKeyword, reqVO.getKeyword())
                .likeIfPresent(CmsContentNewsDO::getInfoSource, reqVO.getInfoSource())
                .eqIfPresent(CmsContentNewsDO::getPaid, reqVO.getPaid())
                .eqIfPresent(CmsContentNewsDO::getComment, reqVO.getComment())
                .eqIfPresent(CmsContentNewsDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CmsContentNewsDO::getCountClick, reqVO.getCountClick())
                .eqIfPresent(CmsContentNewsDO::getCountLike, reqVO.getCountLike())
                .eqIfPresent(CmsContentNewsDO::getCountDisliking, reqVO.getCountDisliking())
                .eqIfPresent(CmsContentNewsDO::getCountCollection, reqVO.getCountCollection())
                .eqIfPresent(CmsContentNewsDO::getCountScore, reqVO.getCountScore())
                .orderByDesc(CmsContentNewsDO::getId));
    }

}