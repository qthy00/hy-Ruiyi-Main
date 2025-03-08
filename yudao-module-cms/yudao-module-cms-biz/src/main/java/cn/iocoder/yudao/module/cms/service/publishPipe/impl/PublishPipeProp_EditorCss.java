package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import com.alibaba.excel.util.StringUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 发布通道属性：文章编辑器自定义样式文件
 * @date 2025/3/8 02:21
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_EditorCss.KEY)
public class PublishPipeProp_EditorCss implements CmsPublishPipeProp {

    public static final String KEY = "editorCss";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "文章编辑器自定义样式";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Site, PublishPipePropUseType.Catalog);
    }

    public static String getValue(
            String publishPipeCode,
            Map<String, Map<String, Object>> firstPublishPipeProps,
            Map<String, Map<String, Object>> secondPublishPipeProps
    ) {
        String v = StringUtils.EMPTY;
        if (Objects.nonNull(firstPublishPipeProps)) {
            v = MapUtils.getString(firstPublishPipeProps.get(publishPipeCode), KEY, StringUtils.EMPTY);
            if (StringUtils.isEmpty(v) && Objects.nonNull(secondPublishPipeProps)) {
                v = MapUtils.getString(secondPublishPipeProps.get(publishPipeCode), KEY, StringUtils.EMPTY);
            }
        }
        return v;
    }
}
