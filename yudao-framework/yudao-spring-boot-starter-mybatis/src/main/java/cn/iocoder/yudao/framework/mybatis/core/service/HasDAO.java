package cn.iocoder.yudao.framework.mybatis.core.service;

import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @author Lilia
 * @Description HasDAO
 * @date 2025/2/24 15:42
 **/
public interface HasDAO<D extends IService<?>> {

    D dao();
}
