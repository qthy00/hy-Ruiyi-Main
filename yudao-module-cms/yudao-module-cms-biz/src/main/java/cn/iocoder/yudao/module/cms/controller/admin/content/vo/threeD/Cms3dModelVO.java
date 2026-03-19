package cn.iocoder.yudao.module.cms.controller.admin.content.vo.threeD;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.BaseContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.threeD.Cms3dModelDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 23:20
 **/
@Getter
@Setter
public class Cms3dModelVO extends BaseContentVO {

    /**
     * 模型名称
     */
    private String modelName;
    /**
     * 面数量，如10000=1万面，影响性能
     */
    private Integer polyCount;
    /**
     * 顶点数量（模型精细度参考）
     */
    private Integer vertexCount;
    /**
     * 是否包含纹理：0=否，1=是
     */
    private Boolean texture;
    /**
     * 纹理分辨率
     */
    private String textureResolution;
    /**
     * 材质类型（如PBR物理渲染、标准材质、卡通材质）
     */
    private String materialType;
    /**
     * 兼容软件
     */
    private String compatibleSoftware;
    /**
     * 支持渲染器
     */
    private String rendererSupport;
    /**
     * 是否带骨骼绑定：0=否，1=是
     */
    private Boolean rigged;
    /**
     * 是否包含动画：0=否，1=是
     */
    private Boolean animated;
    /**
     * 版权授权范围：个人非商用、企业商用
     */
    private CopyrightScopeEnum copyrightScope;
    /**
     * 预览视频（展示模型旋转/动画效果，无则为空）
     */
    private String previewVideo;

    public static Cms3dModelVO newInstance(CmsContentDO content, Cms3dModelDO model) {
        Cms3dModelVO vo = new Cms3dModelVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(model)) {
            vo.initByBaseDO( model);

            vo.setModelName(model.getModelName());
            vo.setPolyCount(model.getPolyCount());
            vo.setVertexCount(model.getVertexCount());
            vo.setTexture(model.getTexture());
            vo.setTextureResolution(model.getTextureResolution());
            vo.setMaterialType(model.getMaterialType());
            vo.setCompatibleSoftware(model.getCompatibleSoftware());
            vo.setRendererSupport(model.getRendererSupport());
            vo.setRigged(model.getRigged());
            vo.setAnimated(model.getAnimated());
            vo.setCopyrightScope(model.getCopyrightScope());
            vo.setPreviewVideo(model.getPreviewVideo());
        }
        return vo;
    }
}
