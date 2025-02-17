package cn.iocoder.yudao.module.cms.config;

import cn.iocoder.yudao.framework.common.util.collection.ArrayUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.utils.SpringUtil;
import cn.iocoder.yudao.module.infra.api.config.ConfigApi;
import jakarta.annotation.Resource;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description 允许上传的文件类型
 * @date 2025/2/16 15:05
 **/

@Data
@Component(AllowUploadFileType.BEAN_PREFIX + AllowUploadFileType.ID)
public class AllowUploadFileType {

    private static final ConfigApi configApi = SpringUtil.getBean(ConfigApi.class);

    public static final String ID = "allow.upload.filetype";

    public static final String BEAN_PREFIX = "FIXED_CONFIG.";
    /**
     * 文件管理默认允许上传的文件类型
     */
    public static final List<String> ALLOWED_UPLOAD_EXTENSION = List.of("bmp", "gif", "jpg", "jpeg", "png", "webp",
            "psd", "ai", "tif", "tiff", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "pdf", "fla", "swf", "js", "css",
            "shtml", "html", "htm", "txt", "ttf", "eot", "mp4", "avi", "rmvb", "mpg", "flv", "mpeg", "rm", "mov", "wmv",
            "wmp", "mp3", "wma", "wav", "ogg", "rar", "zip", "gz", "bz2", "z", "iso", "cab", "jar");

    /**
     * 固定配置参数键名
     */
    private String key;
    /**
     * 固定配置参数名称
     */
    private String name;
    /**
     * 默认值
     */
    private String defaultValue;
    /**
     * 备注
     */
    private String remark;

    public AllowUploadFileType() {
        this.key = ID;
        this.name = "{CONFIG." + ID + "}";
        this.defaultValue = StringUtils.EMPTY;
        this.remark = "默认支持：bmp,gif,jpg,jpeg,png,webp,psd,ai,tif,tiff,doc,docx,xls,xlsx,ppt,pptx,pdf,fla,swf,js,css,shtml,html,htm,txt,ttf,eot,mp4,avi,rmvb,mpg,flv,mpeg,rm,mov,wmv,wmp,mp3,wma,wav,ogg,rar,zip,gz,bz2,z,iso,cab,jar";
    }

    /**
     * 指定文件名或后缀名是否允许上传的文件类型
     *
     * @param ext
     * @return
     */
    public boolean isAllow(String ext) {
        if (StringUtils.isEmpty(ext)) {
            return false;
        }
        if (ext.contains(".")) {
            ext = StringUtils.substringAfterLast(ext, ".");
        }
        if (ALLOWED_UPLOAD_EXTENSION.contains(ext)) {
            return true;
        }
        String configValue = configApi.getConfigValueByKey(ID);
        if (StringUtils.isBlank(configValue)) {
            return false;
        }
        return ArrayUtils.indexOf(ext, configValue.split(",")) > -1;
    }

}
