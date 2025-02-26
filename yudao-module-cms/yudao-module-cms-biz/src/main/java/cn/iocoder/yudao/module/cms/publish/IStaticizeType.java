package cn.iocoder.yudao.module.cms.publish;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 20:18
 **/
public interface IStaticizeType {

    Logger logger = LoggerFactory.getLogger("publish");

    String BEAN_PREFIX = "CmsStaticizeType";

    String getType();

    void staticize(String dataId);
}
