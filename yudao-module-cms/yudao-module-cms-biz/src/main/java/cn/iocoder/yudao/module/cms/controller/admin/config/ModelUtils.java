package cn.iocoder.yudao.module.cms.controller.admin.config;

import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataTableDO;
import cn.iocoder.yudao.module.cms.service.config.CmsDataTableService;
import com.fhs.common.spring.SpringContextUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description 模型工具类
 * @date 2024/4/25 18:44
 **/
@Slf4j
public class ModelUtils {

    /**
     * Model 内存缓存，提升访问速度
     */
    private static Map<Long, CmsDataTableDO> models;

    /**
     * 私有构造方法，避免外部直接实例化
     */
    public static ModelUtils getInstance()  {
        // 在第一次获取实例时进行初始化
        if (models == null) {
            long now = System.currentTimeMillis();
            models = new HashMap<>();
            // 进行其他初始化逻辑
            CmsDataTableService cmsDataTableService = SpringUtil.getBean(CmsDataTableService.class);
            List<CmsDataTableDO> list = cmsDataTableService.getTableList();
            for (CmsDataTableDO model : list) {
                // 缓存
                models.put(model.getId(), model);
            }
            log.info("初始化 ModelUtils 完成，耗时：{} ms", System.currentTimeMillis() - now);
        }
        return Holder.INSTANCE;
    }


    /**
     * 静态内部类用于持有 Singleton 实例
     */
    private static class Holder {
        private static final ModelUtils INSTANCE = new ModelUtils();
    }


    /**
     * 获得指定ID对应的 Model
     *
     * @param id 数据表编号
     * @return Model
     */
    public static CmsDataTableDO getModel(Long id) {
        return models.get(id);
    }

    /**
     * 获得指定Model对应的 tableName
     *
     * @param name  数据表标识
     * @return Model ID
     */
    public static String getModelTableName(String name) {
        for (CmsDataTableDO model : models.values()) {
            if (model.getName().equals(name)) {
                return model.getTableName();
            }
        }
        return null;
    }

    /**
     * 获得所有的 Model中的name
     *
     * @return 全部模型名
     */
    public static List<String> getModelNames() {
        List<String> names = new ArrayList<>();
        models.forEach((k, v) -> names.add(v.getName()));
        return names;
    }


}
