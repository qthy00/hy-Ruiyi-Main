package cn.iocoder.yudao.module.cms.dal.dto.content;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsVideoDO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 11:53
 **/
@Getter
@Setter
public class VideoAlbumDTO extends ContentDTO {

    private List<CmsVideoDO> videoList;
}
