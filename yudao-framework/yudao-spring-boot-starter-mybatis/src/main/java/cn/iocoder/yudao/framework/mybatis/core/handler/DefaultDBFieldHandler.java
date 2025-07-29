package cn.iocoder.yudao.framework.mybatis.core.handler;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseNoDelDO;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 通用参数填充实现类
 * <p>
 * 如果没有显式的对通用参数进行赋值，这里会对通用参数进行填充、赋值
 *
 * @author hexiaowu
 */
public class DefaultDBFieldHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        Object originalObj = metaObject.getOriginalObject();
        if (originalObj == null) return;

        if (originalObj instanceof BaseDO || originalObj instanceof BaseNoDelDO) {
            fillAuditFields(metaObject, originalObj);
        }
    }

    private void fillAuditFields(MetaObject metaObject, Object target) {
        LocalDateTime now = LocalDateTime.now();

        // 通用字段处理
        fillIfNull(metaObject, "createTime", now);
        fillIfNull(metaObject, "updateTime", now);
        fillIfNull(metaObject, "backupTime", now);

        Long userId = WebFrameworkUtils.getLoginUserId();
        if (userId != null) {
            fillIfNull(metaObject, "creator", userId.toString());
            fillIfNull(metaObject, "updater", userId.toString());
            fillIfNull(metaObject, "backupBy", userId.toString());
        }
    }

    private void fillIfNull(MetaObject metaObject, String fieldName, Object value) {
        if (!metaObject.hasGetter(fieldName)) return;

        Object currentValue = metaObject.getValue(fieldName);
        if (currentValue == null) {
            metaObject.setValue(fieldName, value);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        // 更新时间为空，则以当前时间为更新时间
        Object modifyTime = getFieldValByName("updateTime", metaObject);
        if (Objects.isNull(modifyTime)) {
            setFieldValByName("updateTime", LocalDateTime.now(), metaObject);
        }

        // 当前登录用户不为空，更新人为空，则当前登录用户为更新人
        Object modifier = getFieldValByName("updater", metaObject);
        Long userId = WebFrameworkUtils.getLoginUserId();
        if (Objects.nonNull(userId) && Objects.isNull(modifier)) {
            setFieldValByName("updater", userId.toString(), metaObject);
        }
    }
}
