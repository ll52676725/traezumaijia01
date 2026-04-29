package com.zumaiji.util;

import java.util.*;

public class RelationTitleUtil {

    private static final Map<String, List<String>> TITLE_SUGGESTIONS = new HashMap<>();

    static {
        TITLE_SUGGESTIONS.put("father_male", Arrays.asList("父亲", "爸爸", "爸"));
        TITLE_SUGGESTIONS.put("mother_female", Arrays.asList("母亲", "妈妈", "妈"));
        TITLE_SUGGESTIONS.put("son_male", Arrays.asList("儿子", "儿"));
        TITLE_SUGGESTIONS.put("son_female", Arrays.asList("女儿", "闺女"));
        TITLE_SUGGESTIONS.put("sibling_male", Arrays.asList("哥哥", "弟弟", "兄弟"));
        TITLE_SUGGESTIONS.put("sibling_female", Arrays.asList("姐姐", "妹妹", "姐妹"));
        TITLE_SUGGESTIONS.put("spouse_male", Arrays.asList("丈夫", "老公", "先生"));
        TITLE_SUGGESTIONS.put("spouse_female", Arrays.asList("妻子", "老婆", "太太"));
        TITLE_SUGGESTIONS.put("sworn_male", Arrays.asList("义兄", "义弟", "干哥哥", "干弟弟"));
        TITLE_SUGGESTIONS.put("sworn_female", Arrays.asList("义姐", "义妹", "干姐姐", "干妹妹"));
        TITLE_SUGGESTIONS.put("adoptive_male", Arrays.asList("干爸", "干爹", "干儿子"));
        TITLE_SUGGESTIONS.put("adoptive_female", Arrays.asList("干妈", "干娘", "干女儿"));
    }

    public static List<String> getSuggestions(String relationLabel, int targetGender) {
        String genderKey = (targetGender == 1) ? "male" : "female";
        String key = relationLabel + "_" + genderKey;
        
        List<String> suggestions = TITLE_SUGGESTIONS.get(key);
        if (suggestions == null) {
            suggestions = getDefaultSuggestions(relationLabel);
        }
        return suggestions;
    }

    public static String getDefaultTitle(String relationLabel) {
        return switch (relationLabel) {
            case "father" -> "父亲";
            case "mother" -> "母亲";
            case "son" -> "儿子";
            case "daughter" -> "女儿";
            case "sibling" -> "兄弟";
            case "spouse" -> "配偶";
            case "sworn" -> "义兄";
            case "adoptive" -> "干爸";
            default -> "亲属";
        };
    }

    private static List<String> getDefaultSuggestions(String relationLabel) {
        return switch (relationLabel) {
            case "father" -> Arrays.asList("父亲", "爸爸");
            case "mother" -> Arrays.asList("母亲", "妈妈");
            case "son" -> Arrays.asList("儿子");
            case "daughter" -> Arrays.asList("女儿");
            case "sibling" -> Arrays.asList("哥哥", "弟弟", "姐姐", "妹妹");
            case "spouse" -> Arrays.asList("丈夫", "妻子");
            case "sworn" -> Arrays.asList("义兄", "义弟", "义姐", "义妹");
            case "adoptive" -> Arrays.asList("干爸", "干妈", "干儿子", "干女儿");
            default -> Collections.singletonList("亲属");
        };
    }
}
