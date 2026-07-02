/**
 * 练习11：枚举
 *
 * 难度：★★☆☆☆
 * 预计用时：45分钟
 *
 * 学习目标：
 * 1. 理解枚举的本质（继承 Enum 的 final 类）
 * 2. 掌握带属性枚举、枚举方法
 * 3. 掌握 switch、EnumMap、枚举单例
 * 4. 识别 ordinal 不可持久化等陷阱
 *
 * 提示：完成后对比 答案/Sol11.java，查看逐行讲解与多解法
 */

public class Ex11_Enum {

    public static void main(String[] args) {

        // ==================== 练习1：基本枚举定义 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 定义枚举 Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }
        // 2. 打印所有枚举值（用 values() 遍历）
        // 3. 取 Day.WEDNESDAY 的 name() 和 ordinal()
        //
        // 提示：Day.values() 返回数组，每个值有 .name() 和 .ordinal()

        // TODO: 在这里完成



        // ==================== 练习2：带属性枚举 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 定义枚举 Season，4个值各带中文名和温度描述
        //    SPRING("春天","温暖") SUMMER("夏天","炎热") AUTUMN("秋天","凉爽") WINTER("冬天","寒冷")
        // 2. 提供 getName() 和 getDescription()
        // 3. 遍历所有季节，打印 "春天 - 温暖" 格式
        //
        // 提示：枚举值列表后用分号，构造方法 private，字段建议 final

        // TODO: 在这里完成



        // ==================== 练习3：枚举 + switch ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 写方法 isWeekend(Day day)，用 switch 判断是否周末（SATURDAY/SUNDAY）
        // 2. 测试 MONDAY 和 SUNDAY
        //
        // 提示：switch(day) { case SATURDAY: case SUNDAY: return true; ... }

        // TODO: 在这里完成



        // ==================== 练习4：EnumMap 统计 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 给定 Day[] workDays = { MONDAY, MONDAY, FRIDAY, WEDNESDAY, FRIDAY }
        // 2. 用 EnumMap<Day,Integer> 统计每个 day 出现次数
        // 3. 打印统计结果
        //
        // 提示：EnumMap<Day,Integer>(Day.class)；用 merge 或 getOrDefault 累加

        // TODO: 在这里完成



        // ==================== 练习5：枚举单例 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. 定义枚举单例 Counter { INSTANCE; } 含 private int count 字段和 increment()/getCount()
        // 2. 多次调用 INSTANCE.increment()，打印 getCount()
        // 3. 思考（写注释）：为什么枚举单例线程安全？比双重检查锁单例好在哪里？

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 用枚举实现状态机 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：订单状态机
        //   状态流转：CREATED → PAID → SHIPPED → DELIVERED
        //   每个状态有方法 next() 返回下一个状态；DELIVERED 的 next() 返回自身
        //
        // 要求：
        // 1. 定义枚举 OrderStatus { CREATED, PAID, SHIPPED, DELIVERED }
        // 2. 为枚举定义抽象方法 OrderStatus next()，每个值实现自己的流转
        //    （DELIVERED.next() 返回 DELIVERED）
        // 3. 在 main 中：从 CREATED 开始，连续调用 next() 直到 DELIVERED，打印每次状态
        //
        // 思考：用抽象方法实现状态流转，比用 switch 实现有什么好处？
        //
        // 提示：枚举里写 public abstract OrderStatus next(); 每个值 @Override 实现

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol11.java 查看逐行讲解与多解法");
    }
}
