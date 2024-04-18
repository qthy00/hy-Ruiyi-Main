package cn.iocoder.yudao.module.cms.dal.mysql.infonewssoftpublish;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.admin.infonewssoftpublish.vo.InfoNewsSoftPublishPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.infonewssoftpublish.InfoNewsSoftPublishDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 软件类资讯表 - 正常信息 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface InfoNewsSoftPublishMapper extends BaseMapperX<InfoNewsSoftPublishDO> {

    default PageResult<InfoNewsSoftPublishDO> selectPage(InfoNewsSoftPublishPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<InfoNewsSoftPublishDO>()
                .eqIfPresent(InfoNewsSoftPublishDO::getInfoOriginal, reqVO.getInfoOriginal())
                .likeIfPresent(InfoNewsSoftPublishDO::getTitle, reqVO.getTitle())
                .likeIfPresent(InfoNewsSoftPublishDO::getTitleSub, reqVO.getTitleSub())
                .likeIfPresent(InfoNewsSoftPublishDO::getKeyword, reqVO.getKeyword())
                .likeIfPresent(InfoNewsSoftPublishDO::getInfoSource, reqVO.getInfoSource())
                .eqIfPresent(InfoNewsSoftPublishDO::getPaid, reqVO.getPaid())
                .eqIfPresent(InfoNewsSoftPublishDO::getComment, reqVO.getComment())
                .eqIfPresent(InfoNewsSoftPublishDO::getStatus, reqVO.getStatus())
                .eqIfPresent(InfoNewsSoftPublishDO::getCountClick, reqVO.getCountClick())
                .eqIfPresent(InfoNewsSoftPublishDO::getCountLike, reqVO.getCountLike())
                .eqIfPresent(InfoNewsSoftPublishDO::getCountDisliking, reqVO.getCountDisliking())
                .eqIfPresent(InfoNewsSoftPublishDO::getCountCollection, reqVO.getCountCollection())
                .eqIfPresent(InfoNewsSoftPublishDO::getCountScore, reqVO.getCountScore())
                .orderByDesc(InfoNewsSoftPublishDO::getId));
    }

}