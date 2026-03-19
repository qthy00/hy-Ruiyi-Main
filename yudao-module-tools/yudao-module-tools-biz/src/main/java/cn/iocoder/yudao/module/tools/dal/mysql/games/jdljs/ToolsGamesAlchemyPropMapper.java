package cn.iocoder.yudao.module.tools.dal.mysql.games.jdljs;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.tools.controller.app.games.fkdl.vo.ToolsGamesPropsPageReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.jdljs.ToolsGamesAlchemyPropDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 简单的炼金术-道具物品 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ToolsGamesAlchemyPropMapper extends BaseMapperX<ToolsGamesAlchemyPropDO> {

    default PageResult<ToolsGamesAlchemyPropDO> selectPage(ToolsGamesPropsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ToolsGamesAlchemyPropDO>()
                .eqIfPresent(ToolsGamesAlchemyPropDO::getType, reqVO.getType())
                .eqIfPresent(ToolsGamesAlchemyPropDO::getColor, reqVO.getColor())
                .likeIfPresent(ToolsGamesAlchemyPropDO::getName, reqVO.getName())
                .eqIfPresent(ToolsGamesAlchemyPropDO::getFileUrl, reqVO.getFileUrl())
                .eqIfPresent(ToolsGamesAlchemyPropDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ToolsGamesAlchemyPropDO::getSort, reqVO.getSort())
                .orderByDesc(ToolsGamesAlchemyPropDO::getId));
    }

    default List<ToolsGamesAlchemyPropDO> selectList(ToolsGamesPropsPageReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<ToolsGamesAlchemyPropDO>()
                .likeIfPresent(ToolsGamesAlchemyPropDO::getName, reqVO.getName())
                .eqIfPresent(ToolsGamesAlchemyPropDO::getType, reqVO.getType())
                .eqIfPresent(ToolsGamesAlchemyPropDO::getStatus, reqVO.getStatus())
                .orderByAsc(ToolsGamesAlchemyPropDO::getColor, ToolsGamesAlchemyPropDO::getId));
    }

}