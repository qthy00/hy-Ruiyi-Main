package cn.iocoder.yudao.module.tools.service.games.fkdl;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo.ToolsGamesFormulaSaveReqVO;

import java.lang.reflect.Method;
import java.util.function.Consumer;

/**
 * @author Lilia
 * @Description
 * @date 2025/8/19 23:11
 **/
public class FormulaHandler<T> {

    private final Class<T> entityClass;
    private final Consumer<T> insertAction;

    public FormulaHandler(Class<T> entityClass, Consumer<T> insertAction) {
        this.entityClass = entityClass;
        this.insertAction = insertAction;
    }

    /**
     * 执行创建操作
     */
    public Integer create(ToolsGamesFormulaSaveReqVO reqVO) {
        // 转换为实体对象
        T entity = BeanUtils.toBean(reqVO, entityClass);

        // 处理道具ID排序
        Integer propaId = reqVO.getPropaId();
        Integer propbId = reqVO.getPropbId();
        int minPropId = Math.min(propaId, propbId);
        int maxPropId = Math.max(propaId, propbId);

        // 设置排序后的ID和审核状态（使用反射或方法引用处理不同实体类的字段设置）
        setEntityProperties(entity, minPropId, maxPropId);

        // 执行插入操作
        insertAction.accept(entity);

        // 返回ID（假设所有实体类都有getId()方法）
        return getEntityId(entity);
    }

    /**
     * 设置实体对象的属性
     */
    private void setEntityProperties(T entity, int minPropId, int maxPropId) {
        try {
            // 设置道具ID
            Method setPropaId = entityClass.getMethod("setPropaId", Integer.class);
            Method setPropbId = entityClass.getMethod("setPropbId", Integer.class);
            setPropaId.invoke(entity, minPropId);
            setPropbId.invoke(entity, maxPropId);

            // 设置审核状态
            Method setIsExamine = entityClass.getMethod("setIsExamine", Integer.class);
            setIsExamine.invoke(entity, 1);
        } catch (Exception e) {
            throw new RuntimeException("设置实体属性失败", e);
        }
    }

    /**
     * 获取实体对象的ID
     */
    private Integer getEntityId(T entity) {
        try {
            Method getId = entityClass.getMethod("getId");
            return (Integer) getId.invoke(entity);
        } catch (Exception e) {
            throw new RuntimeException("获取实体ID失败", e);
        }
    }
}
