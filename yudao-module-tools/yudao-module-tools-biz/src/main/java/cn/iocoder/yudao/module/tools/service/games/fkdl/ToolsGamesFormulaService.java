package cn.iocoder.yudao.module.tools.service.games.fkdl;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo.ToolsGamesFormulaPageReqVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo.ToolsGamesFormulaRespVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo.ToolsGamesFormulaSaveReqVO;
import jakarta.validation.Valid;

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
    void deleteGamesFormula(Integer id, String game);

    /**
     * 获得方块大陆-合成公式
     *
     * @param id 编号
     * @return 方块大陆-合成公式
     */
    ToolsGamesFormulaRespVO getGamesFormula(Integer id, String game);


    List<ToolsGamesFormulaRespVO> getByUnorderedFields(Integer idA, Integer idB, Long author, String game);

    List<ToolsGamesFormulaRespVO> getGamesFormulaListByResultId(Integer resultId, Long author, String game);


    void passed(Integer id, String game);

    PageResult<ToolsGamesFormulaRespVO> getUncheckPage(ToolsGamesFormulaPageReqVO pageReqVO);
}