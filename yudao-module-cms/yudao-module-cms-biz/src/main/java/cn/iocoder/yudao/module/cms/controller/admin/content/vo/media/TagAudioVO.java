package cn.iocoder.yudao.module.cms.controller.admin.content.vo.media;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.TagBaseVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsAudioDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 03:48
 **/
@Schema(description = "管理后台 - 音频 Response VO")
@Data
public class TagAudioVO extends TagBaseVO {

    @Schema(description = "音频ID")
    private Long audioId;

    @Schema(description = "所属内容ID")
    private Long contentId;

    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "音频标题")
    private String title;

    @Schema(description = "作者")
    private String author;

    @Schema(description = "简介")
    private String description;

    @Schema(description = "音频类型")
    private String type;

    @Schema(description = "音频路径")
    private String path;

    @Schema(description = "预览路径")
    private String src;

    @Schema(description = "文件大小，单位：字节")
    private Long fileSize;

    @Schema(description = "格式")
    private String format;

    @Schema(description = "时长，单位：毫秒")
    private Long duration;

    @Schema(description = "编码方式")
    private String decoder;

    @Schema(description = "声道数")
    private Integer channels;

    @Schema(description = "比特率")
    private Integer bitRate;

    @Schema(description = "采样率")
    private Integer samplingRate;

    @Schema(description = "排序值")
    private Integer sortFlag;

    public static TagAudioVO newInstance(CmsAudioDO audio) {
        TagAudioVO vo = new TagAudioVO();
        vo.setAudioId(audio.getId());
        vo.setContentId(audio.getContentId());
        vo.setSiteId(audio.getSiteId());
        vo.setTitle(audio.getTitle());
        vo.setAuthor(audio.getAuthor());
        vo.setDescription(audio.getDescription());
        vo.setType(audio.getType());
        vo.setPath(audio.getPath());
        vo.setFileSize(audio.getFileSize());
        vo.setFormat(audio.getFormat());
        vo.setDuration(audio.getDuration());
        vo.setDecoder(audio.getDecoder());
        vo.setChannels(audio.getChannels());
        vo.setBitRate(audio.getBitRate());
        vo.setSamplingRate(audio.getSamplingRate());
        vo.setSortFlag(audio.getSortFlag());
        vo.setCreateBy(audio.getCreator());
        vo.setUpdateBy(audio.getUpdater());
        vo.setCreateTime(audio.getCreateTime());
        vo.setUpdateTime(audio.getUpdateTime());
        vo.setRemark(audio.getRemark());
        return vo;
    }
}
