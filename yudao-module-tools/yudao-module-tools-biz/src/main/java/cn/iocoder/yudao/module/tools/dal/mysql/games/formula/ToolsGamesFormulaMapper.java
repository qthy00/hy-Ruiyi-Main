package cn.iocoder.yudao.module.tools.dal.mysql.games.formula;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaPageReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.formula.ToolsGamesFormulaDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 方块大陆-合成公式 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ToolsGamesFormulaMapper extends BaseMapperX<ToolsGamesFormulaDO> {

    default PageResult<ToolsGamesFormulaDO> selectPage(ToolsGamesFormulaPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ToolsGamesFormulaDO>()
                .eqIfPresent(ToolsGamesFormulaDO::getPropaId, reqVO.getPropaId())
                .eqIfPresent(ToolsGamesFormulaDO::getPropbId, reqVO.getPropbId())
                .eqIfPresent(ToolsGamesFormulaDO::getResultId, reqVO.getResultId())
                .eqIfPresent(ToolsGamesFormulaDO::getPercentage, reqVO.getPercentage())
                .eqIfPresent(ToolsGamesFormulaDO::getAuthor, reqVO.getAuthor())
                .eqIfPresent(ToolsGamesFormulaDO::getIsExamine, reqVO.getIsExamine())
                .betweenIfPresent(ToolsGamesFormulaDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ToolsGamesFormulaDO::getId));
    }

}