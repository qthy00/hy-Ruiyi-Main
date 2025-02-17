package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.hutool.core.io.file.FileNameUtil;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceType;
import lombok.RequiredArgsConstructor;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 14:56
 **/
@RequiredArgsConstructor
@Component(CmsResourceType.BEAN_NAME_PREFIX + ResourceType_Audio.ID)
public class ResourceType_Audio implements CmsResourceType{

    public final static String ID = "audio";

    public static final  String NAME = "音频";

    public final static String[] SuffixArray = { "mp3", "wav", "wma", "ogg", "aiff", "aac", "flac", "mid" };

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

    public static boolean isAudio(String path) {
        String ext = FileNameUtil.extName(path);
        return Objects.nonNull(path) && ArrayUtils.contains(SuffixArray, ext);
    }

    @Override
    public byte[] process(CmsResourceDO resource, byte[] bytes) throws IOException {
        return CmsResourceType.super.process(resource, bytes);
    }
}
