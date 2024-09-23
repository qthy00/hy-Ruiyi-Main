package cn.iocoder.yudao.module.cms.service.cache;

import org.apache.poi.ss.formula.functions.T;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author Lilia
 * @Description 需要自定义的redis缓存接口
 * @date 2024-09-22 10:42
 **/
public interface CmsCacheService {

    void set(String var1, String var2, long var3);

    void setList(String key, List<Object> values, long time) ;

    boolean exists(String var1);

    void delete(String var1);

    String get(String var1);

    List<String> getList(String var1);

    default Long increment(String key, long val) {
        return 0L;
    }

}
