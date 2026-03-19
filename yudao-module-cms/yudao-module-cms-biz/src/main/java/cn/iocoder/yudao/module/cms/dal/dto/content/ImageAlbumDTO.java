package cn.iocoder.yudao.module.cms.dal.dto.content;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 11:27
 **/
@Getter
@Setter
public class ImageAlbumDTO extends ContentDTO {

    private List<CmsImageDO> imageList;
}

