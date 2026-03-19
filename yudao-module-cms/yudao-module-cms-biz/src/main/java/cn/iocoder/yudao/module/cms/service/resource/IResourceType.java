package cn.iocoder.yudao.module.cms.service.resource;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dto.resource.FileAttribute;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Lilia
 * @Description 资源类型接口
 * @date 2025/2/16 14:20
 **/
public interface IResourceType {

    /**
     * Bean名称前缀
     */
    String BEAN_NAME_PREFIX = "ResourceType_";

    /**
     * 站点上传资源文件目录
     */
    String UploadResourceDirectory = "resources/";

    /**
     * 唯一标识
     */
    String getId();

    /**
     * 名称
     */
    String getName();

    /**
     * 资源类型所用后缀
     */
    String[] getUsableSuffix();

    /**
     * 校验文件后缀是否符合当前资源类型
     *
     * @param suffix 后缀
     * @return
     */
    default boolean check(String suffix) {
        return ArrayUtils.contains(this.getUsableSuffix(), suffix.toLowerCase());
    }

    default boolean checkMineType(MultipartFile file){
        return true;
    }

    default String getUploadPath() {
        return UploadResourceDirectory + this.getId() + StrUtils.SLASH;
    }

    /**
     * 处理资源：提取资源属性、添加水印等
     *
     * @param resource 资源实体类
     * @throws IOException
     */
    default byte[] process(CmsResourceDO resource, byte[] bytes) throws IOException {
        resource.setFileSize((long) bytes.length);
        return bytes;
    }

    default void asyncProcess(CmsResourceDO resource) {}
    default CmsResourceDO syncProcess(CmsResourceDO resource) {
        return resource;
    }


    default Map<String, Object> filePreviewHandle(FileAttribute attribute, String page){
        return new HashMap<>();
    }
}
