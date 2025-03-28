package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.framework.common.util.image.ImageHelper;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Resource;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.infra.enums.FileStorageTypeConstants;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.core.Environment;
import freemarker.template.SimpleNumber;
import freemarker.template.SimpleScalar;
import freemarker.template.TemplateBooleanModel;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：生成图片缩略图
 * @date 2025/3/18 03:14
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class ImageSizeFunction extends AbstractFunc {

    private static final String FUNC_NAME = "imageSize";

    private static final String DESC = "获得图片缩放图函数，不在的缩略图会自动创建，例如：`${imageSize(content.logo, 300, 300)}`";

    private static final String ARG1_NAME = "图片资源内部路径（iurl://）";

    private static final String ARG1_DESC = "仅支持处理内部资源图片（iurl://）";

    private static final String ARG2_NAME = "宽度";

    private static final String ARG3_NAME = "高度";

    private static final String ARG4_NAME = "是否居中裁剪";

    private final CmsSiteService siteService;

    private final CmsResourceService resourceService;

    @Override
    public String getFuncName() {
        return FUNC_NAME;
    }

    @Override
    public String getDesc() {
        return DESC;
    }

    @Override
    public Object exec0(Object... args) throws TemplateModelException {
        if (args.length < 3 || ObjectUtils.isAnyNull(args)) {
            return StringUtils.EMPTY;
        }
        String iurl = ((SimpleScalar) args[0]).getAsString();
        int width = ((SimpleNumber) args[1]).getAsNumber().intValue();
        int height = ((SimpleNumber) args[2]).getAsNumber().intValue();
        if (width <= 0 || width >= 6144 || height <= 0 || height >= 6144) {
            throw new TemplateModelException("Function[imageSize]: make sure the width/height is between 0 - 6144.");
        }
        if (!InternalUrlUtils.isInternalUrl(iurl)) {
            return iurl; // 非内部链接直接返回
        }
        boolean crop = false; // 是否在缩放后进行居中裁剪，默认：false
        if (args.length == 4) {
            crop = ((TemplateBooleanModel) args[3]).getAsBoolean();
        }
        TemplateContext context = FreeMarkerUtils.getTemplateContext(Environment.getCurrentEnvironment());
        InternalURL internalUrl = InternalUrlUtils.parseInternalUrl(iurl);
        if (Objects.isNull(internalUrl) || !InternalDataType_Resource.ID.equals(internalUrl.getType())) {
            return iurl;
        }
        String actualUrl = InternalUrlUtils.getActualUrl(internalUrl, context.getPublishPipeCode(),
                context.isPreview());
        String siteResourceRoot = SiteUtils.getSiteResourceRoot(siteService.getSite(Long.valueOf(internalUrl.getParams().get("sid"))));
        String destPath = StringUtils.substringBeforeLast(internalUrl.getPath(), ".") + "_" + width + "x" + height
                + "." + StringUtils.substringAfterLast(internalUrl.getPath(), ".");
        if (Files.exists(Path.of(siteResourceRoot + destPath))) {
            return StringUtils.substringBeforeLast(actualUrl, ".") + "_" + width + "x" + height + "."
                    + StringUtils.substringAfterLast(actualUrl, ".");
        }
        try {
            CmsResourceDO resource = this.resourceService.getResource(internalUrl.getId());
            if (Objects.nonNull(resource) && FileStorageTypeConstants.LOCAL.equals(resource.getStorageType())) {
                if (crop) {
                    String ext = FileExUtils.getExtension(resource.getPath());
                    File file = new File(siteResourceRoot + resource.getPath());
                    try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
                        try (FileInputStream is = new FileInputStream(file)) {
                            ImageHelper.of(is).format(ext).centerCropAndResize(width, height).to(os);
                        }
                        Files.write(file.toPath(), os.toByteArray());
                    }
                } else {
                    ImageHelper.of(new File(siteResourceRoot + resource.getPath()))
                            .resize(width, height)
                            .toFile(new File(siteResourceRoot + destPath));
                }
                actualUrl = StringUtils.substringBeforeLast(actualUrl, ".") + "_" + width + "x" + height + "."
                        + StringUtils.substringAfterLast(actualUrl, ".");
            }
        } catch (Exception e) {
            log.warn("Generate thumbnail failed: {}", actualUrl, e);
        }
        return actualUrl;
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(
                new FuncArg(ARG1_NAME, FuncArgType.String, true, ARG1_DESC),
                new FuncArg(ARG2_NAME, FuncArgType.Int, true),
                new FuncArg(ARG3_NAME, FuncArgType.Int, true),
                new FuncArg(ARG4_NAME, FuncArgType.Boolean, false)
        );
    }
}
