package cn.iocoder.yudao.module.cms.controller.admin.content.vo.threeD;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.threeD.Cms3dModelDO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 23:20
 **/
@Getter
@Setter
public class Cms3dModelVO extends ContentVO {

    /**
     * 模型名称
     */
    private String modelName;
    /**
     * 文件格式
     */
    private String format;
    /**
     * 文件大小-保存字节数后转对应M,G等单位
     */
    private Long fileSize;

    private String fileSizeName;
    /**
     * 文件MD5值
     */
    private String md5;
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
     * 模型作者
     */
    private String author;
    /**
     * 版权归属,单独管理,int 单选
     */
    private Integer copyright;
    /**
     * 版权授权范围：个人非商用、企业商用
     */
    private String copyrightScope;
    /**
     * 发布日期
     */
    private LocalDateTime releaseDate;
    /**
     * 预览视频（展示模型旋转/动画效果，无则为空）
     */
    private String previewVideo;
    /**
     * 预览图，缩略图
     */
    private String previewImage;
    /**
     * 高清预览图
     */
    private String previewImageHigh;
    /**
     * 详情
     */
    private String detail;
    /**
     * 是否下载远程图片
     */
    private Boolean downloadRemoteImage;
    /**
     * 下载收费模式开关（0=免费，1=会员免费，2=积分下载，3=金额下载）
     */
    private Integer payMode;
    /**
     * 下载所需金额（单位：分）
     */
    private Integer downloadPrice;
    /**
     * 累计下载次数
     */
    private Long downloadCount;
    /**
     * 下载消耗积分
     */
    private Integer downloadPoint;
    /**
     * 下载地址-站内
     */
    private String downloadUrl;
    /**
     * 下载地址-网盘
     */
    private String downloadUrlWp;
    /**
     * 下载地址-采集
     */
    private String downloadUrlCj;
    /**
     * 解压密码（仅压缩包资源，无则为空）
     */
    private String extractPassword;
    public static Cms3dModelVO newInstance(CmsContentDO content, Cms3dModelDO model) {
        Cms3dModelVO vo = new Cms3dModelVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(model)) {
            vo.setModelName(model.getModelName());
            vo.setFormat(model.getFormat());
            vo.setFileSize(model.getFileSize());
            vo.setFileSizeName(model.getFileSizeName());
            vo.setMd5(model.getMd5());
            vo.setPolyCount(model.getPolyCount());
            vo.setVertexCount(model.getVertexCount());
            vo.setTexture(model.getTexture());
            vo.setTextureResolution(model.getTextureResolution());
            vo.setMaterialType(model.getMaterialType());
            vo.setCompatibleSoftware(model.getCompatibleSoftware());
            vo.setRendererSupport(model.getRendererSupport());
            vo.setRigged(model.getRigged());
            vo.setAnimated(model.getAnimated());
            vo.setAuthor(model.getAuthor());
            vo.setCopyright(model.getCopyright());
            vo.setCopyrightScope(model.getCopyrightScope());
            vo.setReleaseDate(model.getReleaseDate());
            vo.setPreviewVideo(model.getPreviewVideo());
            vo.setPreviewImage(model.getPreviewImage());
            vo.setPreviewImageHigh(model.getPreviewImageHigh());
            vo.setDetail(model.getDetail());
            vo.setDownloadRemoteImage(model.getDownloadRemoteImage());
            vo.setPayMode(model.getPayMode());
            vo.setDownloadPrice(model.getDownloadPrice());
            vo.setDownloadCount(model.getDownloadCount());
            vo.setDownloadPoint(model.getDownloadPoint());
            vo.setDownloadUrl(model.getDownloadUrl());
            vo.setDownloadUrlWp(model.getDownloadUrlWp());
            vo.setDownloadUrlCj(model.getDownloadUrlCj());
            vo.setExtractPassword(model.getExtractPassword());
        }
        return vo;
    }
}
