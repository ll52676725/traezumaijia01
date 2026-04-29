package com.zumaiji.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zumaiji.common.Constants;
import com.zumaiji.entity.SysConfig;
import com.zumaiji.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class SystemService {

    private final SysConfigMapper sysConfigMapper;

    public Map<String, Object> getAppConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("family", getFamilyConfig());
        config.put("member", getMemberConfig());
        config.put("relation", getRelationConfig());
        config.put("post", getPostConfig());
        config.put("event", getEventConfig());
        config.put("reminder", getReminderConfig());
        config.put("role", getRoleConfig());
        config.put("gender", getGenderConfig());
        config.put("visibility", getVisibilityConfig());
        config.put("notification", getNotificationTypeConfig());
        return config;
    }

    private Map<String, Object> getFamilyConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("maxMemberCount", 500);
        config.put("maxGuardians", 2);
        config.put("codeExpireHours", 24);
        return config;
    }

    private Map<String, Object> getMemberConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        
        List<Map<String, Object>> options = new ArrayList<>();
        
        Map<String, Object> unknown = new LinkedHashMap<>();
        unknown.put("value", 0);
        unknown.put("label", "未知");
        unknown.put("color", "#999999");
        options.add(unknown);
        
        Map<String, Object> male = new LinkedHashMap<>();
        male.put("value", 1);
        male.put("label", "男");
        male.put("color", "#1890ff");
        options.add(male);
        
        Map<String, Object> female = new LinkedHashMap<>();
        female.put("value", 2);
        female.put("label", "女");
        female.put("color", "#ff4d4f");
        options.add(female);
        
        config.put("genders", options);
        
        List<String> professions = Arrays.asList(
                "教师", "医生", "工程师", "农民", "工人",
                "商人", "军人", "公务员", "学生", "退休",
                "自由职业", "其他"
        );
        config.put("professions", professions);
        
        return config;
    }

    private Map<String, Object> getRelationConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        
        List<Map<String, Object>> types = new ArrayList<>();
        
        Map<String, Object> blood = new LinkedHashMap<>();
        blood.put("value", 1);
        blood.put("label", "血缘关系");
        blood.put("icon", "heart");
        blood.put("isBidirectional", true);
        types.add(blood);
        
        Map<String, Object> spouse = new LinkedHashMap<>();
        spouse.put("value", 2);
        spouse.put("label", "配偶关系");
        spouse.put("icon", "couple");
        spouse.put("isBidirectional", true);
        types.add(spouse);
        
        Map<String, Object> sworn = new LinkedHashMap<>();
        sworn.put("value", 3);
        sworn.put("label", "拜把关系");
        sworn.put("icon", "handshake");
        sworn.put("isBidirectional", true);
        types.add(sworn);
        
        Map<String, Object> adoptive = new LinkedHashMap<>();
        adoptive.put("value", 4);
        adoptive.put("label", "收养关系");
        adoptive.put("icon", "adopt");
        adoptive.put("isBidirectional", true);
        types.add(adoptive);
        
        config.put("types", types);
        
        Map<String, List<String>> labels = new LinkedHashMap<>();
        labels.put("father", Arrays.asList("父亲", "爸爸", "爸"));
        labels.put("mother", Arrays.asList("母亲", "妈妈", "妈"));
        labels.put("son", Arrays.asList("儿子", "儿"));
        labels.put("daughter", Arrays.asList("女儿", "闺女"));
        labels.put("sibling", Arrays.asList("哥哥", "弟弟", "姐姐", "妹妹", "兄弟", "姐妹"));
        labels.put("spouse", Arrays.asList("丈夫", "老公", "先生", "妻子", "老婆", "太太"));
        labels.put("sworn", Arrays.asList("义兄", "义弟", "义姐", "义妹", "干哥哥", "干弟弟", "干姐姐", "干妹妹"));
        labels.put("adoptive", Arrays.asList("干爸", "干爹", "干妈", "干娘", "干儿子", "干女儿"));
        
        config.put("labels", labels);
        
        return config;
    }

    private Map<String, Object> getPostConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        
        List<Map<String, Object>> templates = new ArrayList<>();
        
        Map<String, Object> daily = new LinkedHashMap<>();
        daily.put("value", 1);
        daily.put("label", "日常记录");
        daily.put("icon", "journal");
        daily.put("requiredFields", Arrays.asList("content", "eventDate", "visibility"));
        daily.put("visibilityRules", new String[]{"public", "family", "private"});
        templates.add(daily);
        
        Map<String, Object> tomb = new LinkedHashMap<>();
        tomb.put("value", 2);
        tomb.put("label", "扫墓记录");
        tomb.put("icon", "grave");
        tomb.put("requiredFields", Arrays.asList("memberId", "content", "eventDate", "visibility"));
        tomb.put("visibilityRules", new String[]{"public", "family", "private"});
        tomb.put("autoDeceased", true);
        tomb.put("autoTitle", "缅怀记录");
        templates.add(tomb);
        
        Map<String, Object> story = new LinkedHashMap<>();
        story.put("value", 3);
        story.put("label", "故事分享");
        story.put("icon", "story");
        story.put("requiredFields", Arrays.asList("memberId", "content", "visibility"));
        story.put("visibilityRules", new String[]{"public", "family", "private"});
        story.put("optionalEventDate", true);
        templates.add(story);
        
        Map<String, Object> ancestor = new LinkedHashMap<>();
        ancestor.put("value", 4);
        ancestor.put("label", "祖先祭祀");
        ancestor.put("icon", "ancestor");
        ancestor.put("requiredFields", Arrays.asList("memberId", "content", "eventDate", "visibility"));
        ancestor.put("visibilityRules", new String[]{"public", "family"});
        ancestor.put("autoDeceased", true);
        ancestor.put("includeOfferings", true);
        templates.add(ancestor);
        
        config.put("templates", templates);
        
        Map<String, Object> maxLength = new LinkedHashMap<>();
        maxLength.put("content", 300);
        maxLength.put("audio", 300);
        config.put("maxLength", maxLength);
        
        return config;
    }

    private Map<String, Object> getEventConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        
        List<Map<String, Object>> types = new ArrayList<>();
        
        Map<String, Object> tomb = new LinkedHashMap<>();
        tomb.put("value", 1);
        tomb.put("label", "扫墓");
        tomb.put("icon", "grave");
        tomb.put("requiredFields", Arrays.asList("memberId", "eventDate", "title", "participantIds"));
        tomb.put("noteModeRequired", true);
        tomb.put("includeOfferings", true);
        tomb.put("includeNotes", true);
        tomb.put("visibilityRules", new String[]{"admin", "all", "custom"});
        types.add(tomb);
        
        Map<String, Object> gathering = new LinkedHashMap<>();
        gathering.put("value", 2);
        gathering.put("label", "家族聚会");
        gathering.put("icon", "gathering");
        gathering.put("requiredFields", Arrays.asList("eventDate", "title", "participantIds"));
        gathering.put("visibilityRules", new String[]{"admin", "all", "custom"});
        types.add(gathering);
        
        Map<String, Object> birthday = new LinkedHashMap<>();
        birthday.put("value", 3);
        birthday.put("label", "生日");
        birthday.put("icon", "birthday");
        birthday.put("requiredFields", Arrays.asList("memberId", "eventDate", "title", "participantIds"));
        types.add(birthday);
        
        Map<String, Object> memorial = new LinkedHashMap<>();
        memorial.put("value", 4);
        memorial.put("label", "纪念日");
        memorial.put("icon", "memorial");
        memorial.put("requiredFields", Arrays.asList("eventDate", "title", "participantIds"));
        types.add(memorial);
        
        Map<String, Object> other = new LinkedHashMap<>();
        other.put("value", 5);
        other.put("label", "其他");
        other.put("icon", "other");
        other.put("requiredFields", Arrays.asList("eventDate", "title"));
        types.add(other);
        
        config.put("types", types);
        
        Map<String, Object> noteMode = new LinkedHashMap<>();
        noteMode.put("perPerson", 1);
        noteMode.put("unified", 2);
        config.put("noteMode", noteMode);
        
        config.put("noteMaxLength", 200);
        
        return config;
    }

    private Map<String, Object> getReminderConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        
        List<Map<String, Object>> types = new ArrayList<>();
        
        Map<String, Object> tomb = new LinkedHashMap<>();
        tomb.put("value", 1);
        tomb.put("label", "扫墓提醒");
        tomb.put("icon", "grave");
        tomb.put("maxAdvanceDays", 7);
        types.add(tomb);
        
        Map<String, Object> periodic = new LinkedHashMap<>();
        periodic.put("value", 2);
        periodic.put("label", "定期祭祀");
        periodic.put("icon", "ritual");
        periodic.put("lunarSupported", true);
        types.add(periodic);
        
        Map<String, Object> custom = new LinkedHashMap<>();
        custom.put("value", 3);
        custom.put("label", "自定义");
        custom.put("icon", "custom");
        types.add(custom);
        
        config.put("types", types);
        
        List<Integer> advanceDays = Arrays.asList(0, 1, 2, 3, 7);
        config.put("advanceDays", advanceDays);
        
        return config;
    }

    private Map<String, Object> getRoleConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        
        List<Map<String, Object>> roles = new ArrayList<>();
        
        Map<String, Object> creator = new LinkedHashMap<>();
        creator.put("value", 1);
        creator.put("label", "创建者");
        creator.put("permissions", Arrays.asList("all"));
        roles.add(creator);
        
        Map<String, Object> admin = new LinkedHashMap<>();
        admin.put("value", 2);
        admin.put("label", "管理员");
        admin.put("permissions", Arrays.asList(
                "manage_members",
                "manage_events",
                "manage_reminders",
                "audit_applications"
        ));
        roles.add(admin);
        
        Map<String, Object> member = new LinkedHashMap<>();
        member.put("value", 3);
        member.put("label", "普通成员");
        member.put("permissions", Arrays.asList(
                "view_content",
                "create_posts",
                "view_events"
        ));
        roles.add(member);
        
        Map<String, Object> guardian = new LinkedHashMap<>();
        guardian.put("value", 4);
        guardian.put("label", "守护人");
        guardian.put("permissions", Arrays.asList(
                "manage_members",
                "manage_events",
                "manage_reminders"
        ));
        guardian.put("note", "去世成员的管理权限");
        roles.add(guardian);
        
        config.put("roles", roles);
        
        return config;
    }

    private Map<String, Object> getGenderConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        
        List<Map<String, Object>> options = new ArrayList<>();
        
        Map<String, Object> unknown = new LinkedHashMap<>();
        unknown.put("value", 0);
        unknown.put("label", "未知");
        unknown.put("color", "#999999");
        options.add(unknown);
        
        Map<String, Object> male = new LinkedHashMap<>();
        male.put("value", 1);
        male.put("label", "男");
        male.put("color", "#1890ff");
        options.add(male);
        
        Map<String, Object> female = new LinkedHashMap<>();
        female.put("value", 2);
        female.put("label", "女");
        female.put("color", "#ff4d4f");
        options.add(female);
        
        config.put("options", options);
        
        return config;
    }

    private Map<String, Object> getVisibilityConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        
        List<Map<String, Object>> options = new ArrayList<>();
        
        Map<String, Object> pub = new LinkedHashMap<>();
        pub.put("value", 1);
        pub.put("label", "公开");
        pub.put("description", "所有用户可见");
        options.add(pub);
        
        Map<String, Object> family = new LinkedHashMap<>();
        family.put("value", 2);
        family.put("label", "仅家族可见");
        family.put("description", "本家族成员可见");
        options.add(family);
        
        Map<String, Object> priv = new LinkedHashMap<>();
        priv.put("value", 3);
        priv.put("label", "私密");
        priv.put("description", "仅自己可见");
        options.add(priv);
        
        config.put("options", options);
        
        return config;
    }

    private Map<String, Object> getNotificationTypeConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        
        List<Map<String, Object>> types = new ArrayList<>();
        
        Map<String, Object> apply = new LinkedHashMap<>();
        apply.put("value", 1);
        apply.put("label", "加入申请");
        apply.put("icon", "apply");
        types.add(apply);
        
        Map<String, Object> applyPassed = new LinkedHashMap<>();
        applyPassed.put("value", 2);
        applyPassed.put("label", "申请通过");
        applyPassed.put("icon", "check");
        types.add(applyPassed);
        
        Map<String, Object> applyRejected = new LinkedHashMap<>();
        applyRejected.put("value", 3);
        applyRejected.put("label", "申请拒绝");
        applyRejected.put("icon", "cross");
        types.add(applyRejected);
        
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("value", 4);
        event.put("label", "活动提醒");
        event.put("icon", "event");
        types.add(event);
        
        Map<String, Object> tomb = new LinkedHashMap<>();
        tomb.put("value", 5);
        tomb.put("label", "扫墓提醒");
        tomb.put("icon", "grave");
        types.add(tomb);
        
        Map<String, Object> periodic = new LinkedHashMap<>();
        periodic.put("value", 6);
        periodic.put("label", "定期祭祀");
        periodic.put("icon", "ritual");
        types.add(periodic);
        
        Map<String, Object> inherit = new LinkedHashMap<>();
        inherit.put("value", 7);
        inherit.put("label", "继承通知");
        inherit.put("icon", "inherit");
        types.add(inherit);
        
        Map<String, Object> memory = new LinkedHashMap<>();
        memory.put("value", 8);
        memory.put("label", "那年今日");
        memory.put("icon", "memory");
        types.add(memory);
        
        config.put("types", types);
        
        return config;
    }

    public List<Map<String, Object>> getEnums(String type) {
        Map<String, Object> config = getAppConfig();
        Object result = null;
        
        switch (type) {
            case "family":
                result = config.get("family");
                break;
            case "member":
                result = config.get("member");
                break;
            case "relation":
                result = config.get("relation");
                break;
            case "post":
                result = config.get("post");
                break;
            case "event":
                result = config.get("event");
                break;
            case "reminder":
                result = config.get("reminder");
                break;
            case "role":
                result = config.get("role");
                break;
            case "gender":
                result = config.get("gender");
                break;
            case "visibility":
                result = config.get("visibility");
                break;
            case "notification":
                result = config.get("notification");
                break;
            default:
                return new ArrayList<>();
        }
        
        List<Map<String, Object>> list = new ArrayList<>();
        if (result instanceof Map) {
            list.add((Map<String, Object>) result);
        } else if (result instanceof List) {
            return (List<Map<String, Object>>) result;
        }
        
        return list;
    }
}
