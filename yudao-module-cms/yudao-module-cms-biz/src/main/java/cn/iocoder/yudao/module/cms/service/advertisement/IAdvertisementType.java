package cn.iocoder.yudao.module.cms.service.advertisement;

/**
 * @author Lilia
 * @Description 广告素材类型
 * @date 2025/2/27 17:17
 **/
public interface IAdvertisementType {
    /**
     * Bean名称前缀
     */
    public static final String BEAN_NAME_PREFIX = "AdvertisementType_";

    public String getId();

    public String getName();
}
