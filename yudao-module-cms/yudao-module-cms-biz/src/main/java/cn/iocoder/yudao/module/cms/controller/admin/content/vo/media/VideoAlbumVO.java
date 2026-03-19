package cn.iocoder.yudao.module.cms.controller.admin.content.vo.media;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsVideoDO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 11:54
 **/
@Getter
@Setter
public class VideoAlbumVO extends ContentVO {

    private List<CmsVideoDO> videoList;

    public static VideoAlbumVO newInstance(CmsContentDO content, List<CmsVideoDO> videoList) {
        VideoAlbumVO vo = new VideoAlbumVO();
        vo.initByContent(content, true);
        vo.setVideoList(videoList);
        return vo;
    }
}

