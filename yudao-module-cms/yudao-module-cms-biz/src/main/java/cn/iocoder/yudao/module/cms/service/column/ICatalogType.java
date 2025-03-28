package cn.iocoder.yudao.module.cms.service.column;

/**
 * @author Lilia
 * @Description 栏目类型
 * @date 2025/2/26 18:11
 **/
public interface ICatalogType {

    /**
     * Bean名称前缀
     */
    String BEAN_NAME_PREFIX = "CatalogType_";

    /**
     * 栏目类型ID
     */
    String getId();

    /**
     * 栏目类型名称
     */
    String getName();
}
