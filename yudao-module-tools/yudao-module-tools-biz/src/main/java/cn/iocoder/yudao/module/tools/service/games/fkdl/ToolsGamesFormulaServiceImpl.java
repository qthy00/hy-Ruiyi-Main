package cn.iocoder.yudao.module.tools.service.games.fkdl;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.NumberUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo.ToolsGamesFormulaPageReqVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo.ToolsGamesFormulaRespVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo.ToolsGamesFormulaSaveReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.fkdl.ToolsGamesFormulaDO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.fkdl.ToolsGamesPropsDO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.jdljs.ToolsGamesAlchemyFormulaDO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.jdljs.ToolsGamesAlchemyPropDO;
import cn.iocoder.yudao.module.tools.dal.mysql.games.fkdl.ToolsGamesFormulaMapper;
import cn.iocoder.yudao.module.tools.dal.mysql.games.fkdl.ToolsGamesPropsMapper;
import cn.iocoder.yudao.module.tools.dal.mysql.games.jdljs.ToolsGamesAlchemyFormulaMapper;
import cn.iocoder.yudao.module.tools.dal.mysql.games.jdljs.ToolsGamesAlchemyPropMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.lang.reflect.Method;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.tools.enums.ErrorCodeConstants.GAMES_FORMULA_EXISTS;

/**
 * 方块大陆-合成公式 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ToolsGamesFormulaServiceImpl implements ToolsGamesFormulaService {

    @Resource
    private ToolsGamesFormulaMapper gamesFormulaMapper;

    @Resource
    private ToolsGamesAlchemyFormulaMapper gamesAlchemyFormulaMapper;

    @Resource
    private ToolsGamesPropsMapper gamesPropsMapper;

    @Resource
    private ToolsGamesAlchemyPropMapper gamesAlchemyPropMapper;

    @Resource
    private MemberUserApi memberUserApi;

    @Override
    public Integer createGamesFormula(ToolsGamesFormulaSaveReqVO createReqVO) {
        validateUnique(createReqVO);
        String gameType = createReqVO.getGame();

        // 根据游戏类型获取对应的处理器
        FormulaHandler<?> handler = getFormulaHandler(gameType);
        if (handler == null) {
            throw new IllegalArgumentException("不支持的游戏类型: " + gameType);
        }
        // 执行创建逻辑并返回ID
        return handler.create(createReqVO);

    }

    /**
     * 根据游戏类型获取对应的处理器
     */
    private FormulaHandler<?> getFormulaHandler(String gameType) {
        if ("fkdl".equals(gameType)) {
            return new FormulaHandler<ToolsGamesFormulaDO>(
                    ToolsGamesFormulaDO.class,
                    gamesFormulaMapper::insert
            );
        } else if ("jdljs".equals(gameType)) {
            return new FormulaHandler<ToolsGamesAlchemyFormulaDO>(
                    ToolsGamesAlchemyFormulaDO.class,
                    gamesAlchemyFormulaMapper::insert
            );
        }
        return null;
    }


    @Override
    public void deleteGamesFormula(Integer id, String game) {
        if("fkdl".equals(game)) {
            // 删除
            gamesFormulaMapper.deleteById(id);
        }else if("jdljs".equals(game)) {
            // 删除
            gamesAlchemyFormulaMapper.deleteById(id);
        }
    }

    private void validateUnique(ToolsGamesFormulaSaveReqVO createReqVO) {
        Integer idA = createReqVO.getPropaId();
        Integer idB = createReqVO.getPropbId();
        Integer resultId = createReqVO.getResultId();
        String gameType = createReqVO.getGame();

        // 根据游戏类型获取对应的查询器和执行查询的函数
        QueryHandler<?> queryHandler = getQueryHandler(gameType);
        if (queryHandler == null) {
            return; // 或处理未知游戏类型的逻辑
        }

        // 执行查询并检查是否存在重复
        List<?> existing = queryHandler.query(idA, idB, resultId);
        if (CollUtil.isNotEmpty(existing)) {
            throw exception(GAMES_FORMULA_EXISTS);
        }
    }

    /**
     * 根据游戏类型获取对应的查询处理器
     */
    private QueryHandler<?> getQueryHandler(String gameType) {
        if ("fkdl".equals(gameType)) {
            return  (QueryHandler<ToolsGamesFormulaDO>) (a, b, result) -> gamesFormulaMapper.selectList(
                    buildQueryWrapper(ToolsGamesFormulaDO::getResultId,
                            ToolsGamesFormulaDO::getPropaId,
                            ToolsGamesFormulaDO::getPropbId,
                            result, a, b)
            );
        } else if ("jdljs".equals(gameType)) {
            return (QueryHandler<ToolsGamesAlchemyFormulaDO>) (a, b, result) -> gamesAlchemyFormulaMapper.selectList(
                    buildQueryWrapper(ToolsGamesAlchemyFormulaDO::getResultId,
                            ToolsGamesAlchemyFormulaDO::getPropaId,
                            ToolsGamesAlchemyFormulaDO::getPropbId,
                            result, a, b)
            );
        }
        return null;
    }

    /**
     * 构建通用的查询条件封装
     */
    private <T> LambdaQueryWrapperX<T> buildQueryWrapper(
            SFunction<T, Integer> resultIdFunc,
            SFunction<T, Integer> propAFunc,
            SFunction<T, Integer> propBFunc,
            Integer resultId,
            Integer idA,
            Integer idB) {

        return (LambdaQueryWrapperX<T>) new LambdaQueryWrapperX<T>()
                .eq(resultIdFunc, resultId)
                .and(w -> w
                        .or(x -> x.eq(propAFunc, idA).eq(propBFunc, idB))
                        .or(x -> x.eq(propAFunc, idB).eq(propBFunc, idA))
                );
    }

    /**
     * 定义查询处理器函数式接口
     */
    @FunctionalInterface
    private interface QueryHandler<T> {
        List<T> query(Integer idA, Integer idB, Integer resultId);
    }

    @Override
    public ToolsGamesFormulaRespVO getGamesFormula(Integer id, String game) {
        // 定义获取实体的函数映射
        Map<String, Supplier<?>> entitySuppliers = new HashMap<>(2);
        entitySuppliers.put("fkdl", () -> gamesFormulaMapper.selectById(id));
        entitySuppliers.put("jdljs", () -> gamesAlchemyFormulaMapper.selectById(id));

        // 获取对应的实体并转换为VO
        Supplier<?> supplier = entitySuppliers.get(game);
        if (supplier != null) {
            Object entity = supplier.get();
            return entity != null ? BeanUtils.toBean(entity, ToolsGamesFormulaRespVO.class) : null;
        }

        // 不支持的游戏类型返回null或抛出异常
        return null;
    }


    @Override
    public List<ToolsGamesFormulaRespVO> getByUnorderedFields(Integer idA, Integer idB, Long author, String game) {

        // 根据游戏类型获取对应的查询结果
        List<?> entities = queryEntitiesByGameType(idA, idB, author, game);
        if (entities.isEmpty()) {
            return Collections.emptyList();
        }

        // 提取作者ID并获取用户信息
        Set<Long> userIds = extractUserIds(entities);
        Map<Long, MemberUserRespDTO> userMap = getUserMap(userIds);

        // 转换为VO并绑定作者信息
        return convertToVOList(entities, userMap);
    }

    /**
     * 根据游戏类型查询对应的实体列表
     */
    private List<?> queryEntitiesByGameType(Integer idA, Integer idB, Long author, String game) {
        if ("fkdl".equals(game)) {
            return gamesFormulaMapper.selectList(buildFkdlQueryWrapper(idA, idB, author));
        } else if ("jdljs".equals(game)) {
            return gamesAlchemyFormulaMapper.selectList(buildJdljsQueryWrapper(idA, idB, author));
        }
        return Collections.emptyList();
    }

    /**
     * 构建fkdl游戏的查询条件
     */
    private LambdaQueryWrapper<ToolsGamesFormulaDO> buildFkdlQueryWrapper(Integer idA, Integer idB, Long author) {
        return new LambdaQueryWrapper<ToolsGamesFormulaDO>()
                .and(w -> w
                        .or(x -> x.eq(ToolsGamesFormulaDO::getPropaId, idA).eq(ToolsGamesFormulaDO::getPropbId, idB))
                        .or(x -> x.eq(ToolsGamesFormulaDO::getPropaId, idB).eq(ToolsGamesFormulaDO::getPropbId, idA))
                )
                .and(buildExamineAndAuthorCondition(ToolsGamesFormulaDO::getIsExamine,
                        ToolsGamesFormulaDO::getAuthor, author))
                .orderByAsc(ToolsGamesFormulaDO::getPropaId);
    }

    /**
     * 构建jdljs游戏的查询条件
     */
    private LambdaQueryWrapper<ToolsGamesAlchemyFormulaDO> buildJdljsQueryWrapper(Integer idA, Integer idB, Long author) {
        return new LambdaQueryWrapper<ToolsGamesAlchemyFormulaDO>()
                .and(w -> w
                        .or(x -> x.eq(ToolsGamesAlchemyFormulaDO::getPropaId, idA)
                                .eq(ToolsGamesAlchemyFormulaDO::getPropbId, idB))
                        .or(x -> x.eq(ToolsGamesAlchemyFormulaDO::getPropaId, idB)
                                .eq(ToolsGamesAlchemyFormulaDO::getPropbId, idA))
                )
                .and(buildExamineAndAuthorCondition(ToolsGamesAlchemyFormulaDO::getIsExamine,
                        ToolsGamesAlchemyFormulaDO::getAuthor, author))
                .orderByAsc(ToolsGamesAlchemyFormulaDO::getPropaId);
    }

    /**
     * 构建审核状态和作者的查询条件（通用方法）
     */
    private <T> Consumer<LambdaQueryWrapper<T>> buildExamineAndAuthorCondition(
            SFunction<T, Integer> isExamineFunc,
            SFunction<T, String> authorFunc,
            Long author) {

        return w -> {
            w.or(x -> x.eq(isExamineFunc, 0));
            if (author != null) {
                w.or(x -> x.eq(authorFunc, author.toString()));
            }
        };
    }

    /**
     * 从实体列表中提取作者ID
     */
    private Set<Long> extractUserIds(List<?> entities) {
        return entities.stream()
                .map(entity -> {
                    try {
                        // 反射获取author字段值（假设所有实体类都有getAuthor()方法）
                        Method getAuthorMethod = entity.getClass().getMethod("getAuthor");
                        String authorStr = (String) getAuthorMethod.invoke(entity);
                        return StrUtils.isNotEmpty(authorStr) ? Long.valueOf(authorStr) : null;
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * 获取用户信息映射
     */
    private Map<Long, MemberUserRespDTO> getUserMap(Set<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return memberUserApi.getUserMap(userIds);
    }

    /**
     * 转换为VO列表并绑定作者信息
     */
    private List<ToolsGamesFormulaRespVO> convertToVOList(List<?> entities, Map<Long, MemberUserRespDTO> userMap) {
        return entities.stream()
                .map(entity -> {
                    ToolsGamesFormulaRespVO vo = BeanUtils.toBean(entity, ToolsGamesFormulaRespVO.class);
                    bindAuthorInfo(vo, userMap);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 绑定作者信息到VO
     */
    private void bindAuthorInfo(ToolsGamesFormulaRespVO vo, Map<Long, MemberUserRespDTO> userMap) {
        Long authorId = null;
        try {
            authorId = Long.valueOf(vo.getAuthor());
        } catch (NumberFormatException e) {
            // 解析失败保持null
        }
        MemberUserRespDTO member = authorId != null ? userMap.get(authorId) : null;
        String authorName = (member != null) ?
                Objects.toString(member.getNickname(), member.getUid()) : "未知作者";
        vo.setAuthor(authorName);
    }


    @Override
    public List<ToolsGamesFormulaRespVO> getGamesFormulaListByResultId(Integer resultId, Long author, String game) {

        // 根据游戏类型获取对应的查询结果
        List<?> entities = queryEntitiesByGameType(resultId, author, game);
        if (entities.isEmpty()) {
            return Collections.emptyList();
        }

        // 提取作者ID并获取用户信息
        Set<Long> userIds = extractUserIds(entities);
        Map<Long, MemberUserRespDTO> userMap = getUserMap(userIds);

        // 转换为VO并绑定作者信息
        return convertToVOList(entities, userMap);
    }

    private List<?> queryEntitiesByGameType(Integer resultId, Long author, String game) {
        if ("fkdl".equals(game)) {
            return gamesFormulaMapper.selectList(buildFkdlQueryWrapper(resultId, author));
        } else if ("jdljs".equals(game)) {
            return gamesAlchemyFormulaMapper.selectList(buildJdljsQueryWrapper(resultId, author));
        }
        return Collections.emptyList();
    }
    /**
     * 构建fkdl游戏的查询条件
     */
    private LambdaQueryWrapper<ToolsGamesFormulaDO> buildFkdlQueryWrapper(Integer resultId, Long author) {
        return new LambdaQueryWrapper<ToolsGamesFormulaDO>()
                .eq(ToolsGamesFormulaDO::getResultId, resultId)
                .and(buildExamineAndAuthorCondition(ToolsGamesFormulaDO::getIsExamine,
                        ToolsGamesFormulaDO::getAuthor, author))
                .orderByAsc(ToolsGamesFormulaDO::getPropaId);
    }

    /**
     * 构建jdljs游戏的查询条件
     */
    private LambdaQueryWrapper<ToolsGamesAlchemyFormulaDO> buildJdljsQueryWrapper(Integer resultId, Long author) {
        return new LambdaQueryWrapper<ToolsGamesAlchemyFormulaDO>()
                .eq(ToolsGamesAlchemyFormulaDO::getResultId, resultId)
                .and(buildExamineAndAuthorCondition(ToolsGamesAlchemyFormulaDO::getIsExamine,
                        ToolsGamesAlchemyFormulaDO::getAuthor, author))
                .orderByAsc(ToolsGamesAlchemyFormulaDO::getPropaId);
    }


    @Override
    public void passed(Integer id, String game) {
        if("fkdl".equals(game)){
            ToolsGamesFormulaDO gamesFormula = new ToolsGamesFormulaDO()
                    .setId( id)
                    .setIsExamine(0);
            gamesFormulaMapper.updateById(gamesFormula);
        }else if("jdljs".equals(game)){
            ToolsGamesAlchemyFormulaDO gamesAlchemyFormula = new ToolsGamesAlchemyFormulaDO()
                    .setId( id)
                    .setIsExamine(0);
            gamesAlchemyFormulaMapper.updateById(gamesAlchemyFormula);
        }

    }

    @Override
    public PageResult<ToolsGamesFormulaRespVO> getUncheckPage(ToolsGamesFormulaPageReqVO pageReqVO) {
        // 统一设置未审核状态，提取游戏类型变量避免重复调用
        pageReqVO.setIsExamine(1);
        String gameType = pageReqVO.getGame();
        PageResult<ToolsGamesFormulaRespVO> pageResult = new PageResult<>();
        // 1. 根据游戏类型获取对应的配方分页数据（使用函数式接口消除重复if-else）
        PageResult<?> rawPageResult = getRawPageResult(gameType, pageReqVO);
        if (rawPageResult == null || rawPageResult.getList().isEmpty()) {
            return pageResult; // 空结果直接返回
        }

        // 转换为统一的分页结果VO
        pageResult = BeanUtils.toBean(rawPageResult, ToolsGamesFormulaRespVO.class);
        List<ToolsGamesFormulaRespVO> formulaList = pageResult.getList();

        // 2. 获取并处理作者信息
        Set<Long> userIds = extractUserIds(formulaList);
        Map<Long, MemberUserRespDTO> userMap = getUserMap(userIds);

        // 3. 获取并处理道具信息
        Map<Integer, ToolsGamesPropsDO> propMap = getPropMap(gameType, formulaList);

        // 4. 转换VO并绑定关联信息
        List<ToolsGamesFormulaRespVO> voList = formulaList.stream()
                .map(formula -> buildFormulaVO(formula, userMap, propMap))
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    /**
     * 根据游戏类型获取原始分页数据
     */
    private PageResult<?> getRawPageResult(String gameType, ToolsGamesFormulaPageReqVO pageReqVO) {
        if ("fkdl".equals(gameType)) {
            return gamesFormulaMapper.selectPage(pageReqVO);
        } else if ("jdljs".equals(gameType)) {
            return gamesAlchemyFormulaMapper.selectPage(pageReqVO);
        }
        return new PageResult<>(); // 未知游戏类型返回空分页
    }

    /**
     * 根据游戏类型获取道具信息映射
     */
    private Map<Integer, ToolsGamesPropsDO> getPropMap(String gameType, List<ToolsGamesFormulaRespVO> formulaList) {
        // 提取所有关联的道具ID
        Set<Integer> propIds = formulaList.stream()
                .flatMap(item -> Stream.of(item.getPropaId(), item.getPropbId(), item.getResultId()))
                .filter(Objects::nonNull) // 过滤null值
                .collect(Collectors.toSet());

        if (propIds.isEmpty()) {
            return Collections.emptyMap();
        }

        // 根据游戏类型获取对应的道具列表
        List<ToolsGamesPropsDO> propsList;
        if ("fkdl".equals(gameType)) {
            propsList = gamesPropsMapper.selectList(ToolsGamesPropsDO::getId, propIds);
        } else if ("jdljs".equals(gameType)) {
            List<ToolsGamesAlchemyPropDO> list = gamesAlchemyPropMapper.selectList(ToolsGamesAlchemyPropDO::getId, propIds);
            propsList = BeanUtils.toBean(list, ToolsGamesPropsDO.class);
        } else {
            propsList = Collections.emptyList();
        }

        // 转换为ID->道具的映射
        return propsList.stream()
                .collect(Collectors.toMap(ToolsGamesPropsDO::getId, item -> item));
    }

    /**
     * 构建单个配方VO（封装属性绑定逻辑）
     */
    private ToolsGamesFormulaRespVO buildFormulaVO(ToolsGamesFormulaRespVO formula,
                                                   Map<Long, MemberUserRespDTO> userMap,
                                                   Map<Integer, ToolsGamesPropsDO> propMap) {
        // 处理作者信息
        Long authorId = NumberUtils.parseLong(formula.getAuthor());
        MemberUserRespDTO member = authorId != null ? userMap.get(authorId) : null;
        formula.setAuthor((member != null) ?
                Objects.toString(member.getNickname(), member.getUid()) : "未知作者");

        ToolsGamesPropsDO prop1 = propMap.get(formula.getPropaId());
        ToolsGamesPropsDO prop2 = propMap.get(formula.getPropbId());
        ToolsGamesPropsDO prop3 = propMap.get(formula.getResultId());

        formula.setPropaName(prop1 != null ? prop1.getName() : "未知道具");
        formula.setPropbName(prop1 != null ? prop2.getName() : "未知道具");
        formula.setResultName(prop1 != null ? prop3.getName() : "未知道具");

        formula.setPropaUrl(prop1 != null ? prop1.getFileUrl() : "");
        formula.setPropbUrl(prop1 != null ? prop2.getFileUrl() : "");
        formula.setResultUrl(prop1 != null ? prop3.getFileUrl() : "");

        formula.setPropaColor(prop1 != null ? prop1.getColor() : 0);
        formula.setPropbColor(prop1 != null ? prop2.getColor() : 0);
        formula.setResultColor(prop1 != null ? prop3.getColor() : 0);

        return formula;
    }

}