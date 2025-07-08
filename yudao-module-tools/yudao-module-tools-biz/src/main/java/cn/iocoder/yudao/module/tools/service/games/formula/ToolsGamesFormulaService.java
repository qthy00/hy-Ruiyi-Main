package cn.iocoder.yudao.module.tools.service.games.formula;

import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaPageReqVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaSaveReqVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.formula.ToolsGamesFormulaDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.awt.*;
import java.util.List;

/**
 * 方块大陆-合成公式 Service 接口
 *
 * @author Lilia
 */
public interface ToolsGamesFormulaService {

    /**
     * 创建方块大陆-合成公式
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createGamesFormula(@Valid ToolsGamesFormulaSaveReqVO createReqVO);


    /**
     * 删除方块大陆-合成公式
     *
     * @param id 编号
     */
    void deleteGamesFormula(Integer id);

    /**
     * 获得方块大陆-合成公式
     *
     * @param id 编号
     * @return 方块大陆-合成公式
     */
    ToolsGamesFormulaDO getGamesFormula(Integer id);

    /**
     * 获得方块大陆-合成公式分页
     *
     * @param pageReqVO 分页查询
     * @return 方块大陆-合成公式分页
     */
    PageResult<ToolsGamesFormulaDO> getGamesFormulaPage(ToolsGamesFormulaPageReqVO pageReqVO);

    List<ToolsGamesFormulaDO> getByUnorderedFields(Integer idA, Integer idB, Long author);

    List<ToolsGamesFormulaDO> getGamesFormulaListByResultId(Integer resultId, Long author);


    void passed(Integer id);
}