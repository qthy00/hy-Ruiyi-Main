package cn.iocoder.yudao.module.tools.dal.mysql.games.fkdl;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.tools.controller.app.games.fkdl.vo.ToolsGamesPropsPageReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.fkdl.ToolsGamesPropsDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 道具物品（方块大陆） Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ToolsGamesPropsMapper extends BaseMapperX<ToolsGamesPropsDO> {

    default PageResult<ToolsGamesPropsDO> selectPage(ToolsGamesPropsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ToolsGamesPropsDO>()
                .eqIfPresent(ToolsGamesPropsDO::getType, reqVO.getType())
                .eqIfPresent(ToolsGamesPropsDO::getColor, reqVO.getColor())
                .eqIfPresent(ToolsGamesPropsDO::getLevel, reqVO.getLevel())
                .likeIfPresent(ToolsGamesPropsDO::getName, reqVO.getName())
                .eqIfPresent(ToolsGamesPropsDO::getFileUrl, reqVO.getFileUrl())
                .eqIfPresent(ToolsGamesPropsDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ToolsGamesPropsDO::getSort, reqVO.getSort())
                .orderByDesc(ToolsGamesPropsDO::getId));
    }

}