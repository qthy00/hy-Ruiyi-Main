package cn.iocoder.yudao.module.cms.dal.dataobject.content.threeD;

import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BaseBackupContentDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.beans.BeanUtils;

/**
 * 三维模型 备份 DO
 *
 * @author Lilia
 */
@TableName(value = BCms3dModelDO.TABLE_NAME, autoResultMap = true)
@Data
public class BCms3dModelDO extends BaseBackupContentDO<Cms3dModelDO> {

    public static final String TABLE_NAME = DataSourceEnum.BACKUP_TABLE_PREFIX + Cms3dModelDO.TABLE_NAME;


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


    @Override
    public Cms3dModelDO toSourceEntity() {
        Cms3dModelDO entity = new Cms3dModelDO();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

}