package cn.iocoder.yudao.module.tools.dal.mysql.games.jdljs;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo.ToolsGamesFormulaPageReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.jdljs.ToolsGamesAlchemyFormulaDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 简单的炼金术-合成公式 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ToolsGamesAlchemyFormulaMapper extends BaseMapperX<ToolsGamesAlchemyFormulaDO> {

    default PageResult<ToolsGamesAlchemyFormulaDO> selectPage(ToolsGamesFormulaPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ToolsGamesAlchemyFormulaDO>()
                .eqIfPresent(ToolsGamesAlchemyFormulaDO::getPropaId, reqVO.getPropaId())
                .eqIfPresent(ToolsGamesAlchemyFormulaDO::getPropbId, reqVO.getPropbId())
                .eqIfPresent(ToolsGamesAlchemyFormulaDO::getResultId, reqVO.getResultId())
                .eqIfPresent(ToolsGamesAlchemyFormulaDO::getPercentage, reqVO.getPercentage())
                .eqIfPresent(ToolsGamesAlchemyFormulaDO::getAuthor, reqVO.getAuthor())
                .eqIfPresent(ToolsGamesAlchemyFormulaDO::getIsExamine, reqVO.getIsExamine())
                .orderByDesc(ToolsGamesAlchemyFormulaDO::getId));
    }

}