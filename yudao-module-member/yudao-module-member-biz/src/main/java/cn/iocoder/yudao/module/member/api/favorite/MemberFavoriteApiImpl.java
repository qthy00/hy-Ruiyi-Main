package cn.iocoder.yudao.module.member.api.favorite;

import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.FavoriteSaveReqVO;
import cn.iocoder.yudao.module.member.service.favorite.FavoriteService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-20 0:10
 **/
@Service
@Validated
public class MemberFavoriteApiImpl implements MemberFavoriteApi {

    @Resource
    private FavoriteService favoriteService;


    @Override
    public void addFavorite(Long dataId, Integer type) {
        FavoriteSaveReqVO reqVO = new FavoriteSaveReqVO()
                .setUserId(getLoginUserId())
                .setDataId(dataId);
        if (type != null) {
            reqVO.setType(type);
        }
        favoriteService.createFavorite(reqVO);
    }

    @Override
    public void removeFavorite(Long dataId, Integer type) {
        if(type == null){
            type = 0;
        }
        favoriteService.deleteFavoriteByDataId(dataId, type, getLoginUserId());
    }
}
