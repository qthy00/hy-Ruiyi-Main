package cn.iocoder.yudao.module.tools.service.mentalTest.mbti;

import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/11 11:15
 **/
@Component
public class MbtiDescriptions {

    private static final Map<String, String> descriptions = Map.ofEntries(
            Map.entry("INTJ", "建筑师，富有想象力和战略性思维，一切皆在计划之中。"),
            Map.entry("INTP", "逻辑学家，具有创造力的发明家，对知识有着不可抑制的渴望。"),
            Map.entry("ENTJ", "指挥官，大胆、富有想象力且意志强大的领导者，总能找到或创造解决方法。"),
            Map.entry("ENTP", "辩论家，聪明好奇的思考者，无法抵挡智力挑战的诱惑。"),
            Map.entry("INFJ", "提倡者，安静神秘，但非常鼓舞人心且不知疲倦的理想主义者。"),
            Map.entry("INFP", "调停者，富有诗意、善良且无私的人，总是热衷于帮助正义事业。"),
            Map.entry("ENFJ", "主人公，具有魅力并能激励人心的领导者，能够让听众为之着迷。"),
            Map.entry("ENFP", "竞选者，充满活力，富有创意，善于交际的自由人，总能找到微笑的理由。"),
            Map.entry("ISTJ", "物流师，务实且注重事实的人，可靠性不容置疑。"),
            Map.entry("ISFJ", "守卫者，非常专注和热情的保护者，总是随时准备保护他们所爱的人。"),
            Map.entry("ESTJ", "总经理，出色的管理者，在管理事物或人的方面无与伦比。"),
            Map.entry("ESFJ", "执政官，非常关心他人，善于社交，受人欢迎，总是乐于助人。"),
            Map.entry("ISTP", "鉴赏家，大胆而实际的实验家，擅长使用各种形式的工具。"),
            Map.entry("ISFP", "探险家，灵活有魅力的艺术家，时刻准备着探索和体验新鲜事物。"),
            Map.entry("ESTP", "企业家，聪明、充满活力且洞察力极强之人，真正喜欢充满刺激和危险的生活。"),
            Map.entry("ESFP", "表演者，精力充沛、热情，总是心血来潮--有他们在身边，生活永远不会无聊。")
    );


    public static String getDescription(String type) {

        return descriptions.getOrDefault(type, "未知类型");
    }




}