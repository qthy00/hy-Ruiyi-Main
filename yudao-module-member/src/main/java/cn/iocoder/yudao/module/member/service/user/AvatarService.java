package cn.iocoder.yudao.module.member.service.user;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * @author Lilia
 * @Description
 * @date 2025/8/14 05:47
 **/
@Service
public class AvatarService {

    // 直接在代码中定义预设的头像URL列表
    private static final List<String> AVATAR_URLS = Arrays.asList(
            "https://dd.qthy.cc/102/hyserver/image/132508/7b92bc7e90f10c59c57a9acd8694c9e9.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/4fd184b7bb73644d2e2bc8f69cbae036.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/9ee7106b27710479dc72f6e745aa0626.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/ddab44d94863d5a7c21dfcc4870fac3e.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/557d53d5f530c0d36f17d9e9d4d62bb7.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/9a0693977b9e77064d9e7721e2dbe61d.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/a8ee910ae0f57f685129b7c5b7995844.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/2490ce363b770405b35316cdbcf2b2b2.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/90a144c0f2c6588402b9f89459241216.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/c01cb31ee5d3cb1abea497c6872e8c11.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/2d72c79274b657b3cd2b35e2a4400036.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/fbfe0cd815a3d8c66fe5361affebf633.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/256896c598d8f63d6670b379c96ce66b.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/9a3d025dcc5f542403fe0f88a6f7d722.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/4be6998c8dc4690220401991d20b8b17.jpg",
            "https://dd.qthy.cc/102/hyserver/image/132508/d4a05e5799607ebb60e88d95802931c5.jpg"
    );

    private static final Random random = new Random();

    public static String getRandomAvatarUrl() {
        if (AVATAR_URLS.isEmpty()) {
            return "https://dd.qthy.cc/102/hyserver/image/142508/40829d9a354a08ab9b67f0725ce842a1.jpg";
        }

        int randomIndex = random.nextInt(AVATAR_URLS.size());
        return AVATAR_URLS.get(randomIndex);
    }
}
