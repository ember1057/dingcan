package com.example.dingcan.utils;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

/**
 * 预置模拟数据生成器
 * 首次安装时自动插入14个商家、100+菜品、默认用户、预设地址
 */
public class MockDataProvider {

    public static void insertMockData(SQLiteDatabase db) {
        insertUserProfile(db);
        insertMerchants(db);
    }

    private static void insertUserProfile(SQLiteDatabase db) {
        ContentValues cv = new ContentValues();
        cv.put("user_id", Constants.DEFAULT_USER_ID);
        cv.put("nickname", "美食爱好者");
        cv.put("phone", "138****8888");
        cv.put("avatar_res_id", "😊");
        cv.put("default_address", "北京市朝阳区建国路88号 SOHO现代城A座 1001室");
        db.insert("user_profile", null, cv);
    }

    private static void insertMerchants(SQLiteDatabase db) {
        // ========== 商家1: 川味轩 ==========
        long m1 = insertMerchant(db, "川味轩", "ic_merchant_default",
                4.8, 2156, 20.0, 3.0, "30分钟", "1.2km",
                "本店精选上等食材，麻辣鲜香，正宗川味！满30减5元~",
                "中餐");

        long c1_1 = insertCategory(db, "热销爆款", m1, 0);
        long c1_2 = insertCategory(db, "经典川菜", m1, 1);
        long c1_3 = insertCategory(db, "主食小吃", m1, 2);

        insertDish(db, "水煮鱼", 58.0, 68.0, "ic_dish_default",
                "鲜活草鱼，搭配正宗四川花椒辣椒，麻辣鲜香，鱼肉嫩滑入口即化", m1, c1_1,
                856, 4.9, 1, 320, 28.5, 18.2, 12.0);
        insertDish(db, "麻婆豆腐", 22.0, 28.0, "ic_dish_default",
                "嫩豆腐配牛肉末，麻辣烫香，川菜经典之作", m1, c1_1,
                1250, 4.7, 1, 180, 12.0, 10.5, 8.0);
        insertDish(db, "宫保鸡丁", 32.0, 38.0, "ic_dish_default",
                "鸡腿肉配花生米，酸甜麻辣，口感丰富", m1, c1_2,
                980, 4.8, 1, 260, 22.0, 14.0, 10.0);
        insertDish(db, "回锅肉", 36.0, 42.0, "ic_dish_default",
                "五花肉配蒜苗豆瓣酱，肥而不腻，下饭神器", m1, c1_2,
                756, 4.6, 0, 380, 18.5, 28.0, 8.5);
        insertDish(db, "担担面", 18.0, 22.0, "ic_dish_default",
                "正宗四川担担面，芝麻酱搭配肉末，香辣浓郁", m1, c1_3,
                1560, 4.7, 0, 350, 14.0, 12.0, 45.0);
        insertDish(db, "红油抄手", 16.0, 20.0, "ic_dish_default",
                "皮薄馅大，红油浇汁，一口一个满足", m1, c1_3,
                1100, 4.5, 0, 220, 10.0, 8.0, 28.0);
        insertDish(db, "鱼香肉丝", 28.0, 0, "ic_dish_default",
                "经典鱼香味型，酸甜微辣，肉丝嫩滑", m1, c1_2,
                680, 4.6, 0, 240, 16.0, 12.0, 15.0);
        insertDish(db, "酸辣粉", 15.0, 0, "ic_dish_default",
                "红薯粉条配酸辣汤底，开胃爽口", m1, c1_3,
                890, 4.4, 0, 200, 5.0, 3.5, 38.0);

        // ========== 商家2: 粤菜坊 ==========
        long m2 = insertMerchant(db, "粤菜坊", "ic_merchant_default",
                4.9, 3245, 25.0, 2.0, "25分钟", "0.8km",
                "匠心粤菜，清鲜淡雅，原汁原味。新用户首单立减10元！",
                "中餐");

        long c2_1 = insertCategory(db, "招牌推荐", m2, 0);
        long c2_2 = insertCategory(db, "烧腊卤味", m2, 1);
        long c2_3 = insertCategory(db, "汤品点心", m2, 2);

        insertDish(db, "白切鸡", 42.0, 48.0, "ic_dish_default",
                "清远走地鸡，皮爽肉滑，蘸姜葱油，鲜美无比", m2, c2_1,
                1580, 4.9, 1, 280, 25.0, 16.0, 2.0);
        insertDish(db, "蜜汁叉烧", 38.0, 0, "ic_dish_default",
                "精选梅花肉，蜜汁慢烤，外焦里嫩，甜香四溢", m2, c2_2,
                1200, 4.8, 1, 310, 22.0, 18.0, 15.0);
        insertDish(db, "干炒牛河", 28.0, 32.0, "ic_dish_default",
                "河粉配嫩牛肉，镬气十足，粤式经典主食", m2, c2_1,
                980, 4.7, 0, 420, 20.0, 15.0, 52.0);
        insertDish(db, "深井烧鹅", 68.0, 78.0, "ic_dish_default",
                "整只烧鹅腿，皮脆肉嫩，蘸酸梅酱，绝配", m2, c2_2,
                650, 4.9, 1, 450, 32.0, 28.0, 5.0);
        insertDish(db, "虾饺皇", 25.0, 30.0, "ic_dish_default",
                "鲜虾大馅，晶莹剔透，粤式点心之王", m2, c2_3,
                1890, 4.8, 0, 120, 8.0, 3.0, 16.0);
        insertDish(db, "老火靓汤", 22.0, 0, "ic_dish_default",
                "每日现煲，慢火熬制4小时，滋补养生", m2, c2_3,
                750, 4.6, 0, 80, 6.0, 2.0, 8.0);
        insertDish(db, "豉汁蒸排骨", 35.0, 0, "ic_dish_default",
                "小排配豆豉蒜蓉，蒸制鲜嫩入味", m2, c2_1,
                560, 4.7, 0, 290, 18.0, 20.0, 6.0);
        insertDish(db, "肠粉", 12.0, 0, "ic_dish_default",
                "现磨米浆，薄如蝉翼，配特制酱油", m2, c2_3,
                2100, 4.5, 0, 150, 4.0, 2.5, 28.0);

        // ========== 商家3: 汉堡王(模拟) ==========
        long m3 = insertMerchant(db, "汉堡王", "ic_merchant_default",
                4.5, 5680, 15.0, 5.0, "20分钟", "0.5km",
                "火烤牛肉，真正美味！套餐更划算，满40减8~",
                "西式快餐");

        long c3_1 = insertCategory(db, "超值套餐", m3, 0);
        long c3_2 = insertCategory(db, "汉堡单品", m3, 1);
        long c3_3 = insertCategory(db, "小食饮品", m3, 2);

        insertDish(db, "皇堡套餐", 39.0, 45.0, "ic_dish_default",
                "经典火烤牛肉堡+薯条+可乐，分量十足", m3, c3_1,
                3200, 4.6, 1, 850, 32.0, 38.0, 85.0);
        insertDish(db, "双层芝士牛堡", 32.0, 0, "ic_dish_default",
                "双层牛肉饼+双倍芝士，肉食者的最爱", m3, c3_2,
                2100, 4.5, 0, 680, 38.0, 42.0, 35.0);
        insertDish(db, "脆皮炸鸡堡", 22.0, 26.0, "ic_dish_default",
                "酥脆鸡腿排，搭配新鲜生菜和沙拉酱", m3, c3_2,
                1800, 4.4, 0, 520, 24.0, 22.0, 42.0);
        insertDish(db, "黄金薯条(大)", 15.0, 0, "ic_dish_default",
                "外酥里嫩，金黄可口，现炸现卖", m3, c3_3,
                4500, 4.3, 0, 320, 4.0, 14.0, 48.0);
        insertDish(db, "香辣鸡翅(6只)", 18.0, 22.0, "ic_dish_default",
                "外皮酥脆，肉质多汁，微辣口感", m3, c3_3,
                2800, 4.4, 0, 280, 22.0, 16.0, 12.0);
        insertDish(db, "儿童乐园套餐", 25.0, 0, "ic_dish_default",
                "小汉堡+薯条+玩具+果汁，小朋友的最爱", m3, c3_1,
                890, 4.7, 0, 520, 18.0, 16.0, 62.0);
        insertDish(db, "可口可乐(大)", 10.0, 0, "ic_dish_default",
                "冰镇可口可乐，吃汉堡必备", m3, c3_3,
                5200, 4.2, 0, 180, 0, 0, 45.0);

        // ========== 商家4: 幸福茶饮 ==========
        long m4 = insertMerchant(db, "幸福茶饮", "ic_merchant_default",
                4.7, 8900, 10.0, 1.0, "15分钟", "0.3km",
                "鲜果现榨，好茶现泡！新品尝鲜第二杯半价~",
                "茶饮甜品");

        long c4_1 = insertCategory(db, "人气必点", m4, 0);
        long c4_2 = insertCategory(db, "鲜果系列", m4, 1);
        long c4_3 = insertCategory(db, "奶茶系列", m4, 2);

        insertDish(db, "满杯红柚", 18.0, 22.0, "ic_dish_default",
                "新鲜红柚果肉+茉莉绿茶底，清爽解腻", m4, c4_1,
                4200, 4.8, 1, 120, 0.5, 0, 28.0);
        insertDish(db, "多肉葡萄", 22.0, 26.0, "ic_dish_default",
                "手剥巨峰葡萄+芝士奶盖，果肉超多", m4, c4_2,
                3500, 4.9, 1, 150, 1.0, 3.5, 30.0);
        insertDish(db, "烤黑糖波波奶茶", 16.0, 20.0, "ic_dish_default",
                "黑糖挂壁+Q弹珍珠，浓郁奶茶香", m4, c4_3,
                5600, 4.7, 0, 380, 6.0, 8.0, 65.0);
        insertDish(db, "杨枝甘露", 20.0, 0, "ic_dish_default",
                "芒果+西柚+椰奶+西米，料超多的港式甜品", m4, c4_2,
                2800, 4.8, 1, 220, 2.5, 6.0, 38.0);
        insertDish(db, "芋泥波波奶茶", 18.0, 0, "ic_dish_default",
                "软糯芋泥+波波，暖胃治愈系奶茶", m4, c4_3,
                2100, 4.6, 0, 350, 5.0, 7.0, 58.0);
        insertDish(db, "暴打柠檬茶", 12.0, 15.0, "ic_dish_default",
                "新鲜柠檬手打+红茶底，酸甜解暑", m4, c4_1,
                6800, 4.5, 0, 80, 0.2, 0, 18.0);
        insertDish(db, "芝芝莓莓", 24.0, 28.0, "ic_dish_default",
                "鲜草莓+芝士奶盖，酸甜奶香超好喝", m4, c4_2,
                3100, 4.8, 1, 160, 1.5, 4.0, 32.0);
        insertDish(db, "鲜百香果双响炮", 15.0, 0, "ic_dish_default",
                "百香果+椰果+珍珠，三重口感，夏日必备", m4, c4_1,
                4800, 4.7, 0, 100, 0.5, 0, 25.0);

        // ========== 商家5: 兰州拉面 ==========
        long m5 = insertMerchant(db, "兰州拉面", "ic_merchant_default",
                4.6, 4560, 12.0, 2.0, "25分钟", "1.5km",
                "一清二白三红四绿五黄，正宗兰州味道！",
                "面食");

        long c5_1 = insertCategory(db, "招牌面食", m5, 0);
        long c5_2 = insertCategory(db, "盖浇饭", m5, 1);
        long c5_3 = insertCategory(db, "凉菜小食", m5, 2);

        insertDish(db, "兰州牛肉面", 18.0, 22.0, "ic_dish_default",
                "现拉面条+清汤牛肉，一清二白三红四绿五黄", m5, c5_1,
                3890, 4.8, 1, 350, 18.0, 6.0, 52.0);
        insertDish(db, "牛肉炒拉条", 22.0, 0, "ic_dish_default",
                "手工拉条子配牛肉蔬菜爆炒，筋道入味", m5, c5_1,
                1560, 4.6, 0, 480, 22.0, 15.0, 65.0);
        insertDish(db, "大盘鸡拌面", 35.0, 40.0, "ic_dish_default",
                "新疆风味大盘鸡配手工宽面，分量超足", m5, c5_1,
                980, 4.7, 1, 620, 35.0, 25.0, 70.0);
        insertDish(db, "孜然牛肉盖饭", 25.0, 0, "ic_dish_default",
                "牛肉+洋葱+青椒，孜然飘香，米饭管够", m5, c5_2,
                1200, 4.5, 0, 550, 28.0, 18.0, 68.0);
        insertDish(db, "凉皮", 12.0, 0, "ic_dish_default",
                "手工凉皮配秘制辣椒油和麻酱，夏天必吃", m5, c5_3,
                2100, 4.4, 0, 200, 8.0, 5.0, 32.0);
        insertDish(db, "牛肉夹馍", 15.0, 0, "ic_dish_default",
                "现烤白饼夹卤牛肉，外酥里嫩", m5, c5_3,
                1650, 4.6, 0, 280, 16.0, 8.0, 35.0);
        insertDish(db, "番茄鸡蛋面", 14.0, 0, "ic_dish_default",
                "酸甜番茄汤底+手工拉面，家常好味道", m5, c5_1,
                2200, 4.5, 0, 320, 14.0, 8.0, 48.0);
        insertDish(db, "牛肉泡馍", 20.0, 25.0, "ic_dish_default",
                "现掰馍块+牛肉汤慢煮，西北经典", m5, c5_1,
                980, 4.7, 0, 420, 22.0, 10.0, 55.0);

        // ========== 商家6: 日式便当 ==========
        long m6 = insertMerchant(db, "日式便当", "ic_merchant_default",
                4.7, 2890, 25.0, 4.0, "35分钟", "2.0km",
                "精致日料，每日新鲜制作。便当配味增汤，满50减10！",
                "日料");

        long c6_1 = insertCategory(db, "人气便当", m6, 0);
        long c6_2 = insertCategory(db, "寿司刺身", m6, 1);
        long c6_3 = insertCategory(db, "小食沙拉", m6, 2);

        insertDish(db, "照烧鸡腿便当", 32.0, 38.0, "ic_dish_default",
                "去骨鸡腿照烧汁烤制，配米饭+蔬菜沙拉+味增汤", m6, c6_1,
                1560, 4.8, 1, 480, 28.0, 12.0, 55.0);
        insertDish(db, "三文鱼刺身", 48.0, 58.0, "ic_dish_default",
                "进口挪威三文鱼，厚切8片，新鲜直达", m6, c6_2,
                980, 4.9, 1, 180, 20.0, 10.0, 0);
        insertDish(db, "鳗鱼饭", 45.0, 52.0, "ic_dish_default",
                "蒲烧鳗鱼配特制酱汁，日式便当经典", m6, c6_2,
                750, 4.8, 1, 520, 25.0, 16.0, 62.0);
        insertDish(db, "炸猪排便当", 28.0, 35.0, "ic_dish_default",
                "厚切猪排外酥里嫩，配卷心菜丝+特制酱汁", m6, c6_1,
                1200, 4.6, 0, 650, 32.0, 22.0, 58.0);
        insertDish(db, "加州卷(8个)", 22.0, 26.0, "ic_dish_default",
                "蟹棒+牛油果+黄瓜，经典美式寿司卷", m6, c6_2,
                1800, 4.5, 0, 280, 8.0, 6.0, 38.0);
        insertDish(db, "土豆沙拉", 12.0, 0, "ic_dish_default",
                "日式土豆泥沙拉，绵密细腻，清爽开胃", m6, c6_3,
                2200, 4.3, 0, 120, 2.5, 3.5, 18.0);
        insertDish(db, "味增汤", 8.0, 0, "ic_dish_default",
                "传统日式味增汤，豆腐海带，暖心暖胃", m6, c6_3,
                3500, 4.4, 0, 45, 3.0, 1.0, 5.0);
        insertDish(db, "炸虾天妇罗", 25.0, 30.0, "ic_dish_default",
                "大虾裹薄浆炸至金黄，外酥里嫩蘸天汁", m6, c6_3,
                1600, 4.6, 0, 200, 12.0, 10.0, 18.0);
        insertDish(db, "日式咖喱饭", 26.0, 0, "ic_dish_default",
                "浓郁咖喱配土豆胡萝卜鸡肉，米饭免费续", m6, c6_1,
                1800, 4.5, 0, 580, 24.0, 16.0, 72.0);

        // ========== 商家7: 沙县小吃 ==========
        long m7 = insertMerchant(db, "沙县小吃", "ic_merchant_default",
                4.5, 7800, 10.0, 1.0, "20分钟", "0.6km",
                "国民小吃，经济实惠！蒸饺炖罐样样齐全~",
                "中式快餐");

        long c7_1 = insertCategory(db, "招牌必点", m7, 0);
        long c7_2 = insertCategory(db, "炖罐汤品", m7, 1);

        insertDish(db, "柳叶蒸饺", 8.0, 10.0, "ic_dish_default",
                "薄皮大馅，手工现包，一口一个超满足", m7, c7_1,
                5600, 4.7, 1, 280, 12.0, 8.0, 38.0);
        insertDish(db, "拌面", 6.0, 0, "ic_dish_default",
                "花生酱拌面，筋道爽滑，国民经典", m7, c7_1,
                7800, 4.6, 1, 350, 10.0, 6.0, 55.0);
        insertDish(db, "扁肉", 7.0, 9.0, "ic_dish_default",
                "沙县招牌扁肉，皮薄馅弹，汤鲜味美", m7, c7_1,
                6200, 4.8, 0, 180, 14.0, 5.0, 22.0);
        insertDish(db, "茶树菇炖排骨", 15.0, 0, "ic_dish_default",
                "小罐慢炖，汤浓肉烂，营养滋补", m7, c7_2,
                3200, 4.5, 0, 120, 16.0, 8.0, 8.0);
        insertDish(db, "花旗参乌鸡汤", 18.0, 22.0, "ic_dish_default",
                "乌鸡+花旗参，滋补养生，女生最爱", m7, c7_2,
                2100, 4.6, 0, 90, 18.0, 5.0, 3.0);
        insertDish(db, "炒河粉", 10.0, 12.0, "ic_dish_default",
                "大火爆炒河粉+鸡蛋豆芽，锅气十足", m7, c7_1,
                4200, 4.4, 0, 380, 10.0, 6.0, 48.0);
        insertDish(db, "卤鸡腿", 8.0, 0, "ic_dish_default",
                "老卤慢炖鸡腿，肉烂入味，下饭神器", m7, c7_1,
                3200, 4.5, 0, 160, 20.0, 8.0, 2.0);
        insertDish(db, "天麻猪脑汤", 16.0, 0, "ic_dish_default",
                "滋补养生，汤清味醇", m7, c7_2,
                1500, 4.3, 0, 70, 12.0, 6.0, 2.0);

        // ========== 商家8: 杨国福麻辣烫 ==========
        long m8 = insertMerchant(db, "杨国福麻辣烫", "ic_merchant_default",
                4.6, 5200, 15.0, 2.0, "25分钟", "1.8km",
                "骨汤现熬，鲜香麻辣！自选食材，丰俭由人~",
                "麻辣烫");

        long c8_1 = insertCategory(db, "超值套餐", m8, 0);
        long c8_2 = insertCategory(db, "单点荤菜", m8, 1);
        long c8_3 = insertCategory(db, "素菜豆制品", m8, 2);

        insertDish(db, "经典骨汤麻辣烫套餐", 22.0, 28.0, "ic_dish_default",
                "肥牛+午餐肉+鱼豆腐+藕片+土豆+粉丝，经典搭配", m8, c8_1,
                3800, 4.7, 1, 580, 28.0, 22.0, 65.0);
        insertDish(db, "番茄汤底麻辣烫套餐", 24.0, 30.0, "ic_dish_default",
                "虾滑+蟹棒+金针菇+玉米+豆腐泡+宽粉，酸甜浓郁", m8, c8_1,
                2500, 4.8, 1, 450, 22.0, 16.0, 58.0);
        insertDish(db, "肥牛卷(150g)", 16.0, 0, "ic_dish_default",
                "进口肥牛卷，涮烫15秒即食", m8, c8_2,
                4200, 4.5, 0, 280, 20.0, 18.0, 0);
        insertDish(db, "手工虾滑", 12.0, 0, "ic_dish_default",
                "鲜虾手工打制，Q弹爽滑", m8, c8_2,
                3500, 4.6, 0, 120, 14.0, 2.0, 5.0);
        insertDish(db, "豆皮+腐竹组合", 6.0, 0, "ic_dish_default",
                "精选豆制品，吸满汤汁超入味", m8, c8_3,
                2800, 4.3, 0, 90, 8.0, 3.5, 10.0);
        insertDish(db, "午餐肉(200g)", 10.0, 0, "ic_dish_default",
                "经典午餐肉厚切，涮麻辣烫绝配", m8, c8_2,
                3500, 4.4, 0, 180, 12.0, 10.0, 5.0);
        insertDish(db, "宽粉+粉丝组合", 5.0, 0, "ic_dish_default",
                "宽粉Q弹+粉丝吸汁，双倍碳水快乐", m8, c8_3,
                2200, 4.2, 0, 160, 2.0, 0.5, 38.0);
        insertDish(db, "秘制麻辣蘸料", 3.0, 0, "ic_dish_default",
                "杨国福特制干碟蘸料，香的勒", m8, c8_3,
                1800, 4.5, 0, 20, 0, 0.5, 1.0);

        // ========== 商家9: 肯德基 ==========
        long m9 = insertMerchant(db, "肯德基", "ic_merchant_default",
                4.6, 9200, 20.0, 6.0, "20分钟", "0.4km",
                "吮指回味，就在肯德基！疯狂星期四，V我50~",
                "西式快餐");

        long c9_1 = insertCategory(db, "超值桶", m9, 0);
        long c9_2 = insertCategory(db, "汉堡炸鸡", m9, 1);
        long c9_3 = insertCategory(db, "小食甜品", m9, 2);

        insertDish(db, "全家桶", 88.0, 99.0, "ic_dish_default",
                "5块吮指原味鸡+6块香辣鸡翅+2个汉堡+大薯条+可乐*3，全家分享", m9, c9_1,
                4500, 4.8, 1, 1850, 85.0, 95.0, 150.0);
        insertDish(db, "吮指原味鸡(2块)", 18.0, 22.0, "ic_dish_default",
                "11种神秘香料手工裹粉，鲜嫩多汁", m9, c9_2,
                6800, 4.9, 1, 420, 28.0, 24.0, 12.0);
        insertDish(db, "香辣鸡腿堡", 19.0, 24.0, "ic_dish_default",
                "超大鸡腿排+新鲜生菜+沙拉酱，经典美味", m9, c9_2,
                5500, 4.7, 0, 520, 26.0, 22.0, 45.0);
        insertDish(db, "葡式蛋挞(2只)", 12.0, 0, "ic_dish_default",
                "酥脆挞皮+嫩滑蛋液，澳门葡式配方", m9, c9_3,
                8200, 4.8, 0, 180, 4.0, 10.0, 22.0);
        insertDish(db, "新奥尔良烤翅(4只)", 16.0, 0, "ic_dish_default",
                "新奥尔良风味腌制，甜辣可口", m9, c9_3,
                4800, 4.5, 0, 240, 18.0, 14.0, 8.0);
        insertDish(db, "圣代(草莓/巧克力)", 10.0, 0, "ic_dish_default",
                "丝滑冰淇淋+果酱，饭后甜品", m9, c9_3,
                3500, 4.4, 0, 200, 3.0, 6.0, 28.0);

        // ========== 商家10: 黄焖鸡米饭 ==========
        long m10 = insertMerchant(db, "黄焖鸡米饭", "ic_merchant_default",
                4.5, 6500, 12.0, 2.0, "25分钟", "1.0km",
                "一只鸡的传说！鲜香嫩滑，米饭管够~",
                "中式快餐");

        long c10_1 = insertCategory(db, "招牌套餐", m10, 0);
        long c10_2 = insertCategory(db, "加料小菜", m10, 1);

        insertDish(db, "黄焖鸡米饭(小份)", 17.0, 20.0, "ic_dish_default",
                "鲜嫩鸡腿肉+青椒+香菇，秘制酱汁焖制，米饭免费续", m10, c10_1,
                5800, 4.6, 1, 480, 28.0, 16.0, 52.0);
        insertDish(db, "黄焖鸡米饭(大份)", 24.0, 28.0, "ic_dish_default",
                "大份鸡肉量加倍，两人分享刚刚好", m10, c10_1,
                3200, 4.7, 1, 720, 42.0, 24.0, 78.0);
        insertDish(db, "黄焖排骨饭", 22.0, 26.0, "ic_dish_default",
                "排骨炖到脱骨，汤汁浓郁，拌饭神器", m10, c10_1,
                2100, 4.5, 0, 550, 32.0, 20.0, 55.0);
        insertDish(db, "卤蛋", 3.0, 0, "ic_dish_default",
                "卤汁入味，蛋黄绵密，加在饭里绝配", m10, c10_2,
                4500, 4.3, 0, 80, 6.0, 5.0, 1.0);
        insertDish(db, "凉拌黄瓜", 5.0, 0, "ic_dish_default",
                "蒜泥黄瓜，清脆爽口，解腻小菜", m10, c10_2,
                3200, 4.2, 0, 30, 1.0, 0.5, 4.0);
        insertDish(db, "黄焖茄子饭", 16.0, 19.0, "ic_dish_default",
                "茄子吸满汤汁，软糯入味，配米饭一绝", m10, c10_1,
                1800, 4.4, 0, 380, 8.0, 6.0, 48.0);
        insertDish(db, "酸辣土豆丝", 6.0, 0, "ic_dish_default",
                "脆爽土豆丝，酸辣开胃，经典下饭菜", m10, c10_2,
                2800, 4.3, 0, 60, 2.0, 1.0, 12.0);
        insertDish(db, "紫菜蛋花汤", 4.0, 0, "ic_dish_default",
                "清淡鲜美，搭配黄焖鸡刚刚好", m10, c10_2,
                3500, 4.1, 0, 25, 2.0, 0.5, 2.0);

        // ========== 商家11: 蜜雪冰城 ==========
        long m11 = insertMerchant(db, "蜜雪冰城", "ic_merchant_default",
                4.5, 12500, 5.0, 0, "15分钟", "0.2km",
                "你爱我我爱你，蜜雪冰城甜蜜蜜~ 饮料2元起！",
                "茶饮甜品");

        long c11_1 = insertCategory(db, "人气爆款", m11, 0);
        long c11_2 = insertCategory(db, "奶茶系列", m11, 1);
        long c11_3 = insertCategory(db, "果茶冰鲜", m11, 2);

        insertDish(db, "冰鲜柠檬水", 4.0, 0, "ic_dish_default",
                "新鲜柠檬现切现做，清爽解渴，销量冠军", m11, c11_1,
                12500, 4.8, 1, 60, 0.1, 0, 15.0);
        insertDish(db, "珍珠奶茶", 7.0, 9.0, "ic_dish_default",
                "经典珍珠奶茶，Q弹珍珠+浓郁奶茶", m11, c11_2,
                9800, 4.6, 1, 280, 4.0, 5.0, 42.0);
        insertDish(db, "杨枝甘露", 8.0, 10.0, "ic_dish_default",
                "芒果+西柚+椰奶，料多到溢出来", m11, c11_3,
                7800, 4.7, 1, 180, 2.0, 5.0, 35.0);
        insertDish(db, "草莓摇摇奶昔", 7.0, 0, "ic_dish_default",
                "鲜草莓+冰淇淋+牛奶，摇一摇更好喝", m11, c11_1,
                6500, 4.7, 0, 220, 3.0, 6.0, 38.0);
        insertDish(db, "满杯百香果", 6.0, 0, "ic_dish_default",
                "新鲜百香果+绿茶底，酸甜清爽", m11, c11_3,
                5600, 4.5, 0, 90, 0.5, 0, 22.0);
        insertDish(db, "奥利奥圣代", 6.0, 8.0, "ic_dish_default",
                "奥利奥碎+软冰淇淋，甜品控必点", m11, c11_1,
                4500, 4.4, 0, 250, 4.0, 10.0, 32.0);
        insertDish(db, "芝士奶盖红茶", 9.0, 12.0, "ic_dish_default",
                "红茶底+咸香芝士奶盖，层次分明", m11, c11_2,
                3200, 4.5, 0, 160, 3.0, 5.0, 20.0);

        // ========== 商家12: 华莱士 ==========
        long m12 = insertMerchant(db, "华莱士", "ic_merchant_default",
                4.3, 11000, 15.0, 3.0, "25分钟", "1.2km",
                "炸鸡汉堡，好吃不贵！满30减10，超实惠~",
                "西式快餐");

        long c12_1 = insertCategory(db, "超值套餐", m12, 0);
        long c12_2 = insertCategory(db, "炸鸡汉堡", m12, 1);
        long c12_3 = insertCategory(db, "小食饮品", m12, 2);

        insertDish(db, "香辣鸡腿堡套餐", 18.0, 24.0, "ic_dish_default",
                "鸡腿堡+薯条+可乐，性价比之王", m12, c12_1,
                8500, 4.5, 1, 720, 28.0, 32.0, 78.0);
        insertDish(db, "蜜汁手扒鸡", 22.0, 28.0, "ic_dish_default",
                "整只烤鸡蜜汁刷制，鲜嫩多汁用手撕", m12, c12_2,
                6200, 4.6, 1, 550, 38.0, 28.0, 10.0);
        insertDish(db, "香辣鸡翅(4只)", 12.0, 15.0, "ic_dish_default",
                "外酥里嫩，微辣口感，追剧必备", m12, c12_2,
                7800, 4.4, 0, 260, 18.0, 14.0, 10.0);
        insertDish(db, "鸡米花", 10.0, 0, "ic_dish_default",
                "一口一个，外酥里嫩，蘸番茄酱绝配", m12, c12_3,
                6500, 4.3, 0, 280, 16.0, 18.0, 15.0);
        insertDish(db, "黑椒鸡块(8块)", 12.0, 0, "ic_dish_default",
                "黑椒调味鸡胸肉块，鲜嫩不腻", m12, c12_2,
                5200, 4.4, 0, 300, 22.0, 14.0, 8.0);
        insertDish(db, "香甜粟米棒", 7.0, 0, "ic_dish_default",
                "甜玉米现煮，奶香浓郁", m12, c12_3,
                3800, 4.2, 0, 120, 3.0, 2.0, 22.0);
        insertDish(db, "冰镇可乐(大)", 6.0, 0, "ic_dish_default",
                "肥宅快乐水，炸鸡最佳搭档", m12, c12_3,
                9000, 4.1, 0, 150, 0, 0, 38.0);

        // ========== 商家13: 正新鸡排 ==========
        long m13 = insertMerchant(db, "正新鸡排", "ic_merchant_default",
                4.4, 9800, 10.0, 2.0, "20分钟", "0.8km",
                "正新鸡排，鲜嫩多汁！买鸡排送饮料~",
                "炸鸡小吃");

        long c13_1 = insertCategory(db, "招牌鸡排", m13, 0);
        long c13_2 = insertCategory(db, "炸串小食", m13, 1);
        long c13_3 = insertCategory(db, "饮品", m13, 2);

        insertDish(db, "招牌大鸡排", 13.0, 16.0, "ic_dish_default",
                "比脸还大的鸡排！外酥里嫩，买就送酸梅汤", m13, c13_1,
                8500, 4.7, 1, 420, 24.0, 20.0, 18.0);
        insertDish(db, "爆浆鸡排", 15.0, 18.0, "ic_dish_default",
                "鸡排夹芝士，一口爆浆，芝士控必点", m13, c13_1,
                6200, 4.6, 1, 480, 26.0, 22.0, 15.0);
        insertDish(db, "香辣鸡排", 14.0, 0, "ic_dish_default",
                "秘制辣椒腌制，麻辣鲜香超过瘾", m13, c13_1,
                5200, 4.5, 0, 400, 24.0, 20.0, 16.0);
        insertDish(db, "烤鱿鱼串(5串)", 12.0, 0, "ic_dish_default",
                "铁板现烤大鱿鱼，Q弹入味", m13, c13_2,
                4500, 4.4, 0, 150, 18.0, 3.0, 5.0);
        insertDish(db, "炸薯条(大份)", 8.0, 10.0, "ic_dish_default",
                "粗薯条现炸，外酥里软", m13, c13_3,
                3800, 4.2, 0, 300, 4.0, 14.0, 45.0);
        insertDish(db, "冰镇酸梅汤", 5.0, 0, "ic_dish_default",
                "古法熬制酸梅汤，解腻消暑", m13, c13_3,
                7200, 4.3, 0, 50, 0, 0, 12.0);

        // ========== 商家14: 瑞幸咖啡 ==========
        long m14 = insertMerchant(db, "瑞幸咖啡", "ic_merchant_default",
                4.5, 15000, 15.0, 3.0, "15分钟", "0.3km",
                "专业咖啡新鲜式！新用户免费喝，天天9块9~",
                "咖啡饮品");

        long c14_1 = insertCategory(db, "大师咖啡", m14, 0);
        long c14_2 = insertCategory(db, "瑞纳冰系列", m14, 1);
        long c14_3 = insertCategory(db, "轻食甜品", m14, 2);

        insertDish(db, "生椰拿铁", 16.0, 22.0, "ic_dish_default",
                "冷榨生椰浆+浓缩咖啡，丝滑醇厚，断货王", m14, c14_1,
                12000, 4.9, 1, 180, 4.0, 6.0, 14.0);
        insertDish(db, "厚乳拿铁", 15.0, 20.0, "ic_dish_default",
                "精选厚牛乳+浓缩咖啡，奶香浓郁", m14, c14_1,
                9800, 4.8, 1, 200, 5.0, 7.0, 16.0);
        insertDish(db, "标准美式", 12.0, 16.0, "ic_dish_default",
                "经典美式咖啡，醇苦回甘，提神必备", m14, c14_1,
                8500, 4.6, 0, 10, 0, 0, 0);
        insertDish(db, "抹茶瑞纳冰", 18.0, 22.0, "ic_dish_default",
                "日式抹茶+冰沙+奶油顶，夏日消暑神器", m14, c14_2,
                6500, 4.7, 0, 220, 4.0, 8.0, 35.0);
        insertDish(db, "巧克力瑞纳冰", 18.0, 0, "ic_dish_default",
                "浓郁巧克力冰沙+奶油，甜品级享受", m14, c14_2,
                5200, 4.6, 0, 260, 5.0, 10.0, 42.0);
        insertDish(db, "火腿芝士羊角", 12.0, 16.0, "ic_dish_default",
                "法式可颂夹火腿芝士，加热即食", m14, c14_3,
                4200, 4.4, 0, 280, 12.0, 16.0, 25.0);
        insertDish(db, "提拉米苏蛋糕", 16.0, 20.0, "ic_dish_default",
                "意式提拉米苏，咖啡配蛋糕，绝佳下午茶", m14, c14_3,
                3800, 4.5, 0, 350, 6.0, 18.0, 32.0);
    }

    // ========== 辅助插入方法 ==========

    private static long insertMerchant(SQLiteDatabase db, String name, String logoResId,
                                        double rating, int sales, double minPrice,
                                        double deliveryFee, String deliveryTime,
                                        String distance, String announcement, String tag) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("logo_res_id", logoResId);
        cv.put("rating", rating);
        cv.put("monthly_sales", sales);
        cv.put("min_price", minPrice);
        cv.put("delivery_fee", deliveryFee);
        cv.put("delivery_time", deliveryTime);
        cv.put("distance", distance);
        cv.put("announcement", announcement);
        cv.put("is_open", 1);
        cv.put("category_tag", tag);
        cv.put("banner_res_id", "ic_banner_default");
        return db.insert("merchants", null, cv);
    }

    private static long insertCategory(SQLiteDatabase db, String name, long merchantId, int sortOrder) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("merchant_id", merchantId);
        cv.put("sort_order", sortOrder);
        return db.insert("categories", null, cv);
    }

    private static long insertDish(SQLiteDatabase db, String name, double price,
                                    double originalPrice, String imageResId, String desc,
                                    long merchantId, long categoryId, int sales, double rating,
                                    int isRecommended, int calories, double protein,
                                    double fat, double carbs) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("price", price);
        cv.put("original_price", originalPrice);
        cv.put("image_res_id", imageResId);
        cv.put("description", desc);
        cv.put("merchant_id", merchantId);
        cv.put("category_id", categoryId);
        cv.put("monthly_sales", sales);
        cv.put("rating", rating);
        cv.put("is_recommended", isRecommended);
        cv.put("calories", calories);
        cv.put("protein", protein);
        cv.put("fat", fat);
        cv.put("carbs", carbs);
        return db.insert("dishes", null, cv);
    }
}
