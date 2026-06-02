package com.lostfound.android.mock;

import com.lostfound.android.bean.*;

import java.util.ArrayList;
import java.util.List;

public class MockData {

    // ====== 当前模拟用户 ======
    public static UserBean getCurrentUser() {
        UserBean user = new UserBean(1, "2023001", "张三", "13800138001");
        user.setCreateTime("2025-09-01 10:00:00");
        return user;
    }

    // ====== 物品分类 ======
    public static List<GoodsTypeBean> getGoodsTypes() {
        List<GoodsTypeBean> list = new ArrayList<>();
        list.add(new GoodsTypeBean(1, "手机数码"));
        list.add(new GoodsTypeBean(2, "证件卡类"));
        list.add(new GoodsTypeBean(3, "书籍文具"));
        list.add(new GoodsTypeBean(4, "衣物箱包"));
        list.add(new GoodsTypeBean(5, "水杯饰品"));
        list.add(new GoodsTypeBean(6, "其他物品"));
        return list;
    }

    // ====== 失物列表 ======
    public static List<LostGoodsBean> getLostList() {
        List<LostGoodsBean> list = new ArrayList<>();
        list.add(makeLost(1, 1, "张三", 1, "手机数码", "iPhone 15 蓝色",
                "图书馆三楼自习区", "2025-12-01 14:30", 1, "审核通过",
                "蓝色iPhone 15，手机壳透明的，屏保是一只猫"));
        list.add(makeLost(2, 2, "李四", 2, "证件卡类", "校园一卡通",
                "第一食堂", "2025-12-02 12:10", 3, "已认领完成",
                "在食堂吃饭时忘记拿走的校园卡，学号2023002"));
        list.add(makeLost(3, 3, "王五", 3, "书籍文具", "高等数学（上）课本",
                "教学楼A栋301教室", "2025-11-28 16:00", 1, "审核通过",
                "同济版高数上册，封面有王五名字，里面有很多笔记"));
        list.add(makeLost(4, 1, "张三", 5, "水杯饰品", "白色保温杯",
                "操场看台", "2025-12-03 18:00", 0, "待审核",
                "白色膳魔师保温杯，杯身贴了动漫贴纸"));
        list.add(makeLost(5, 2, "李四", 4, "衣物箱包", "灰色连帽卫衣",
                "第二食堂", "2025-12-04 11:40", 1, "审核通过",
                "灰色卫衣，胸口有NIKE标志，L码"));
        list.add(makeLost(6, 3, "王五", 1, "手机数码", "小米充电宝20000mAh",
                "图书馆二楼", "2025-12-05 20:00", 1, "审核通过",
                "白色小米充电宝，有黑色数据线绑在一起"));
        return list;
    }

    private static LostGoodsBean makeLost(long id, long userId, String userName, int typeId, String typeName,
                                          String name, String address, String time, int status, String statusText, String desc) {
        LostGoodsBean b = new LostGoodsBean();
        b.setId(id);
        b.setUserId(userId);
        b.setUserName(userName);
        b.setTypeId(typeId);
        b.setTypeName(typeName);
        b.setGoodsName(name);
        b.setLostAddress(address);
        b.setLostTime(time);
        b.setStatus(status);
        b.setGoodsDesc(desc);
        return b;
    }

    // ====== 拾物列表 ======
    public static List<FindGoodsBean> getFindList() {
        List<FindGoodsBean> list = new ArrayList<>();
        list.add(makeFind(1, 3, "王五", 1, "手机数码", "白色蓝牙耳机",
                "图书馆三楼", "2025-12-01 16:00", 1, "审核通过",
                "捡到一副白色蓝牙耳机，像AirPods，在图书馆三楼靠窗位置"));
        list.add(makeFind(2, 1, "张三", 2, "证件卡类", "学生证",
                "教学楼B栋", "2025-12-02 10:30", 1, "审核通过",
                "在B栋203教室捡到一个学生证，学号2023005"));
        list.add(makeFind(3, 2, "李四", 4, "衣物箱包", "黑色双肩书包",
                "操场", "2025-12-03 15:00", 3, "已认领完成",
                "在操场篮球架下捡到一个黑色双肩包，里面有笔记本和水杯"));
        list.add(makeFind(4, 3, "王五", 6, "其他物品", "折叠雨伞",
                "第一食堂", "2025-12-04 12:00", 0, "待审核",
                "在第一食堂餐桌上捡到一把蓝色折叠雨伞"));
        list.add(makeFind(5, 1, "张三", 3, "书籍文具", "英语四级真题",
                "图书馆五楼", "2025-12-05 19:00", 1, "审核通过",
                "2025年12月四级真题卷，上面写了一个名字叫刘芳"));
        list.add(makeFind(6, 2, "李四", 5, "水杯饰品", "粉色保温杯",
                "第二食堂", "2025-12-06 08:00", 1, "审核通过",
                "粉色保温杯，杯盖上有一个小熊挂件"));
        return list;
    }

    private static FindGoodsBean makeFind(long id, long userId, String userName, int typeId, String typeName,
                                          String name, String address, String time, int status, String statusText, String desc) {
        FindGoodsBean b = new FindGoodsBean();
        b.setId(id);
        b.setUserId(userId);
        b.setUserName(userName);
        b.setTypeId(typeId);
        b.setTypeName(typeName);
        b.setGoodsName(name);
        b.setFindAddress(address);
        b.setFindTime(time);
        b.setStatus(status);
        b.setGoodsDesc(desc);
        return b;
    }

    // ====== 根据ID获取失物详情 ======
    public static LostGoodsBean getLostById(long id) {
        for (LostGoodsBean b : getLostList()) {
            if (b.getId() == id) return b;
        }
        return null;
    }

    // ====== 根据ID获取拾物详情 ======
    public static FindGoodsBean getFindById(long id) {
        for (FindGoodsBean b : getFindList()) {
            if (b.getId() == id) return b;
        }
        return null;
    }

    // ====== 留言缓存（保证留言持久保留，不会被重新创建覆盖） ======
    private static java.util.Map<Long, List<MessageBean>> messageCache = new java.util.HashMap<>();

    // ====== 获取留言 ======
    public static List<MessageBean> getMessages(long publishId) {
        // 如果缓存中已有该物品的留言列表，直接返回
        if (messageCache.containsKey(publishId)) {
            return messageCache.get(publishId);
        }
        // 首次创建留言列表
        List<MessageBean> list = new ArrayList<>();
        MessageBean m1 = new MessageBean();
        m1.setId(1); m1.setPublishType(1); m1.setPublishId(publishId);
        m1.setFromUserId(3); m1.setFromUserName("王五");
        m1.setContent("同学你好，我在图书馆好像看到过这个手机，是放在充电口那边吗？");
        m1.setCreateTime("2025-12-01 16:30");
        list.add(m1);

        MessageBean m2 = new MessageBean();
        m2.setId(2); m2.setPublishType(1); m2.setPublishId(publishId);
        m2.setFromUserId(1); m2.setFromUserName("张三");
        m2.setContent("是的！就是放在充电口那边的台子上");
        m2.setCreateTime("2025-12-01 17:00");
        list.add(m2);

        MessageBean m3 = new MessageBean();
        m3.setId(3); m3.setPublishType(1); m3.setPublishId(publishId);
        m3.setFromUserId(3); m3.setFromUserName("王五");
        m3.setContent("那可能已经被交到图书馆管理员那里了，你去问问看");
        m3.setCreateTime("2025-12-01 17:10");
        list.add(m3);

        messageCache.put(publishId, list); // 存入缓存
        return list;
    }

    // ====== 添加留言到缓存 ======
    public static void addMessage(long publishId, MessageBean msg) {
        // 确保缓存已初始化
        if (!messageCache.containsKey(publishId)) {
            getMessages(publishId);
        }
        messageCache.get(publishId).add(0, msg);
    }

    // ====== 智能匹配推荐（返回失物列表作为推荐） ======
    public static List<LostGoodsBean> getSmartMatch() {
        List<LostGoodsBean> list = new ArrayList<>();
        list.add(getLostById(1));
        list.add(getLostById(3));
        list.add(getLostById(5));
        return list;
    }

    // ====== 我的失物 ======
    public static List<LostGoodsBean> getMyLostList(long userId) {
        List<LostGoodsBean> result = new ArrayList<>();
        for (LostGoodsBean b : getLostList()) {
            if (b.getUserId() == userId) result.add(b);
        }
        return result;
    }

    // ====== 我的拾物 ======
    public static List<FindGoodsBean> getMyFindList(long userId) {
        List<FindGoodsBean> result = new ArrayList<>();
        for (FindGoodsBean b : getFindList()) {
            if (b.getUserId() == userId) result.add(b);
        }
        return result;
    }
}
