package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.module.cms.config.AllowUploadFileType;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 15:01
 **/
@RequiredArgsConstructor
@Component(CmsResourceType.BEAN_NAME_PREFIX + CmsResourceType_File.ID)
public class CmsResourceType_File implements CmsResourceType{

    public final static String ID = "file";

    public static final  String NAME = "文件";

    private final static String[] SuffixArray = AllowUploadFileType.ALLOWED_UPLOAD_EXTENSION.toArray(String[]::new);

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String[] getUsableSuffix() {
        return SuffixArray;
    }
}
