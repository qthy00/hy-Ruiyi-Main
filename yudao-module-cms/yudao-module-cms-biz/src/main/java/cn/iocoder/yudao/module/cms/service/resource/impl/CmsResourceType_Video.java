package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.hutool.core.io.file.FileNameUtil;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceType;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 14:56
 **/
@RequiredArgsConstructor
@Component(CmsResourceType.BEAN_NAME_PREFIX + CmsResourceType_Video.ID)
public class CmsResourceType_Video implements CmsResourceType {

    public final static String ID = "video";

    public static final  String NAME = "视频";

    public final static String[] SuffixArray = { "mp4", "mpg", "mpeg", "rmvb", "rm", "avi", "wmv", "mov", "flv" };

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

    public static boolean isVideo(String path) {
        String ext = FileNameUtil.extName(path);
        return Objects.nonNull(path) && ArrayUtils.contains(SuffixArray, ext);
    }
}
