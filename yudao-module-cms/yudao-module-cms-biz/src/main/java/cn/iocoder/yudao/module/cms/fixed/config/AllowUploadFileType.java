package cn.iocoder.yudao.module.cms.fixed.config;

import cn.iocoder.yudao.framework.common.util.collection.ArrayUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.infra.api.config.ConfigApi;
import cn.iocoder.yudao.module.system.fixed.FixedConfig;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description 允许上传的文件类型
 * @date 2025/2/16 15:05
 **/

@Component(FixedConfig.BEAN_PREFIX + AllowUploadFileType.ID)
public class AllowUploadFileType extends FixedConfig {

    private static final ConfigApi configApi = SpringUtils.getBean(ConfigApi.class);

    public static final String ID = "allow.upload.filetype";

    /**
     * 文件管理默认允许上传的文件类型
     */
    public static final List<String> ALLOWED_UPLOAD_EXTENSION = List.of("bmp", "gif", "jpg", "jpeg", "png", "webp",
            "psd", "ai", "tif", "tiff", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "pdf", "fla", "swf", "js", "css",
            "shtml", "html", "htm", "txt", "ttf", "eot", "mp4", "avi", "rmvb", "mpg", "flv", "mpeg", "rm", "mov", "wmv",
            "wmp", "mp3", "wma", "wav", "ogg", "rar", "zip", "gz", "bz2", "z", "iso", "cab", "jar");



    public AllowUploadFileType() {
        super(ID, "CMS文件上传类型限制", StringUtils.EMPTY,
                "默认支持：bmp,gif,jpg,jpeg,png,webp,psd,ai,tif,tiff,doc,docx,xls,xlsx,ppt,pptx,pdf,fla,swf,js,css,shtml,html,htm,txt,ttf,eot,mp4,avi,rmvb,mpg,flv,mpeg,rm,mov,wmv,wmp,mp3,wma,wav,ogg,rar,zip,gz,bz2,z,iso,cab,jar");
    }

    /**
     * 指定文件名或后缀名是否允许上传的文件类型
     *
     * @param ext
     * @return
     */
    public static boolean isAllow(String ext) {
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
