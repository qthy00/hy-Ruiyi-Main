package cn.iocoder.yudao.module.cms.controller.admin.content.vo.media;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.TagBaseVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsVideoDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 12:27
 **/
@Data
@Schema(description = "管理后台 - 视频 Response VO")
public class TagVideoVO extends TagBaseVO {

    @Schema(description = "视频ID")
    private Long videoId;

    @Schema(description = "所属内容ID")
    private Long contentId;

    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "视频封面图")
    private String cover;

    @Schema(description = "视频封面图")
    private String coverSrc;

    @Schema(description = "视频标题")
    private String title;

    @Schema(description = "简介")
    private String description;

    @Schema(description = "视频类型")
    private String type;

    @Schema(description = "视频路径，如果type==SHARE则存放第三方引用代码")
    private String path;

    @Schema(description = "预览路径")
    private String src;

    @Schema(description = "文件大小")
    private Long fileSize;

    @Schema(description = "视频格式")
    private String format;

    @Schema(description = "时长，单位：毫秒")
    private Long duration;

    @Schema(description = "编码方式")
    private String decoder;

    @Schema(description = "视频宽度")
    private Integer width;

    @Schema(description = "视频高度")
    private Integer height;

    @Schema(description = "比特率")
    private Integer bitRate;

    @Schema(description = "帧率")
    private Integer frameRate;

    @Schema(description = "排序值")
    private Integer sortFlag;

    public static TagVideoVO newInstance(CmsVideoDO video) {
        TagVideoVO vo = new TagVideoVO();
        vo.setVideoId(video.getId());
        vo.setContentId(video.getContentId());
        vo.setSiteId(video.getSiteId());
        vo.setCover(video.getCover());
        vo.setTitle(video.getTitle());
        vo.setDescription(video.getDescription());
        vo.setType(video.getType());
        vo.setPath(video.getPath());
        vo.setFileSize(video.getFileSize());
        vo.setFormat(video.getFormat());
        vo.setDuration(video.getDuration());
        vo.setDecoder(video.getDecoder());
        vo.setWidth(video.getWidth());
        vo.setHeight(video.getHeight());
        vo.setBitRate(video.getBitRate());
        vo.setFrameRate(video.getFrameRate());
        vo.setSortFlag(video.getSortFlag());
        vo.setCreateBy(video.getCreator());
        vo.setUpdateBy(video.getUpdater());
        vo.setCreateTime(video.getCreateTime());
        vo.setUpdateTime(video.getUpdateTime());
        vo.setRemark(video.getRemark());
        return vo;
    }
}
