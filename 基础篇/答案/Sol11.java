/**
 * 答案与详细讲解：枚举
 *
 * 本文件包含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.EnumMap;

public class Sol11 {

    // ==================== 练习1/3 用的枚举 ====================
    enum Day {
        MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
    }

    // ==================== 练习2 用的枚举 ====================
    enum Season {
        SPRING("春天", "温暖"),
        SUMMER("夏天", "炎热"),
        AUTUMN("秋天", "凉爽"),
        WINTER("冬天", "寒冷");

        private final String name;
        private final String description;

        private Season(String name, String description) {   // 构造器必须 private
            this.name = name;
            this.description = description;
        }
        public String getName() { return name; }
        public String getDescription() { return description; }
    }

    // ==================== 练习5 枚举单例 ====================
    enum Counter {
        INSTANCE;
        private int count = 0;
        public void increment() { count++; }
        public int getCount() { return count; }
    }

    // ==================== 练习6 状态机 ====================
    enum OrderStatus {
        CREATED  { @Override public OrderStatus next() { return PAID; } },
        PAID     { @Override public OrderStatus next() { return SHIPPED; } },
        SHIPPED  { @Override public OrderStatus next() { return DELIVERED; } },
        DELIVERED{ @Override public OrderStatus next() { return DELIVERED; } };   // 终态返回自身
        public abstract OrderStatus next();
    }

    public static void main(String[] args) {

        // ==================== 练习1 ====================
        System.out.println("========== 练习1 ==========");
        for (Day d : Day.values()) {                    // values() 返回所有枚举值
            System.out.println(d.name() + " ordinal=" + d.ordinal());
        }
        /*
         * 📚 知识点：
         * 1. Day.values() 是编译器生成的静态方法，返回 Day[]（每次返回新数组，可安全修改）
         * 2. name() 返回声明时的字符串名（"MONDAY"），toString() 默认也返回 name
         * 3. ordinal() 返回声明顺序（0 起）—— 注意：不稳定，勿用于持久化（见陷阱1）
         * 4. 枚举值是单例：Day.MONDAY == Day.valueOf("MONDAY") 恒为 true
         */


        // ==================== 练习2 ====================
        System.out.println("\n========== 练习2 ==========");
        for (Season s : Season.values()) {
            System.out.println(s.getName() + " - " + s.getDescription());
        }
        /*
         * 📚 带属性枚举：
         * 1. 枚举值后跟括号 → 调用对应构造器，如 SPRING("春天","温暖") 调 Season("春天","温暖")
         * 2. 构造器只能 private（或不写，默认 private），保证外部无法 new，实例封闭
         * 3. 字段建议 final：枚举值语义上不可变，final 表达这一约束
         * 4. 本质：Season 是继承 Enum<Season> 的 final 类，SPRING 是它的一个 public static final 实例
         *
         * ⚠️ 常见错误：忘记枚举值列表后的分号
         *    SPRING(...); ← 这个分号必须有，否则编译器无法区分"值列表"和"成员定义"
         */


        // ==================== 练习3 ====================
        System.out.println("\n========== 练习3 ==========");
        System.out.println("MONDAY 是周末? " + isWeekend(Day.MONDAY));    // false
        System.out.println("SUNDAY 是周末? " + isWeekend(Day.SUNDAY));   // true
        /*
         * 📚 枚举 switch：
         * 1. case 后直接写枚举值名（SPRING），不用写 Season.SPRING（编译器从 switch 类型推断）
         * 2. 建议保留 default：即使当前覆盖所有值，未来新增枚举值时不至于静默漏处理
         * 3. 替代方案：把"是否周末"做成枚举的方法/属性，避免散落的 switch（见练习6的抽象方法思路）
         */


        // ==================== 练习4 ====================
        System.out.println("\n========== 练习4 ==========");
        Day[] workDays = { Day.MONDAY, Day.MONDAY, Day.FRIDAY, Day.WEDNESDAY, Day.FRIDAY };
        EnumMap<Day, Integer> counts = new EnumMap<>(Day.class);
        for (Day d : workDays) {
            counts.merge(d, 1, Integer::sum);   // 解法1：merge
            // 解法2：counts.put(d, counts.getOrDefault(d, 0) + 1);
        }
        counts.forEach((d, c) -> System.out.println(d + ": " + c));
        /*
         * 📚 EnumMap 为什么快？
         * 1. 内部用 Object[]，长度=枚举值数量，key 的 ordinal 直接作数组下标 → O(1)
         * 2. 无 hash 计算、无冲突处理、无装箱（key 是枚举单例）
         * 3. 当 key 是枚举时，EnumMap 性能远超 HashMap
         * 4. 同理 EnumSet 用位向量（long 的每一位表示一个枚举值），even faster
         *
         * 💡 选择：key 为枚举 → EnumMap；key 任意 → HashMap
         */


        // ==================== 练习5 ====================
        System.out.println("\n========== 练习5 ==========");
        Counter.INSTANCE.increment();
        Counter.INSTANCE.increment();
        Counter.INSTANCE.increment();
        System.out.println("count = " + Counter.INSTANCE.getCount());   // 3
        /*
         * 📚 枚举单例为什么线程安全、优于双重检查锁？
         *
         * 1. 线程安全：枚举实例在类加载阶段由 JVM 初始化，JVM 保证类加载是线程安全的
         *    （类加载有同步），所以 INSTANCE 的创建天然线程安全。
         *
         * 2. 防反射：反射 java.lang.reflect.Constructor.newInstance() 对枚举类型会
         *    抛 IllegalArgumentException("Cannot reflectively create enum objects")，
         *    无法通过反射创建第二个实例。
         *
         * 3. 防反序列化：枚举的序列化机制特殊——序列化时只存 name，反序列化时通过
         *    Enum.valueOf(name) 返回已有的单例，不会创建新对象。所以序列化不会破坏单例。
         *
         * 对比双重检查锁单例：
         *    - 需要 volatile + 双重检查，容易写错
         *    - 反射可绕过 private 构造创建多实例
         *    - 反序列化会创建新对象（除非实现 readResolve）
         *
         * 枚举单例一行声明解决所有问题，是 Effective Java 推荐的单例实现方式。
         */


        // ==================== 练习6 ====================
        System.out.println("\n========== 练习6 ==========");
        OrderStatus status = OrderStatus.CREATED;
        System.out.println(status);
        status = status.next(); System.out.println(status);   // PAID
        status = status.next(); System.out.println(status);   // SHIPPED
        status = status.next(); System.out.println(status);   // DELIVERED
        status = status.next(); System.out.println(status);   // DELIVERED（终态）

        // 连续推进直到终态
        OrderStatus s = OrderStatus.CREATED;
        while (s != OrderStatus.DELIVERED) {
            s = s.next();
        }
        System.out.println("最终状态: " + s);
        /*
         * 📚 用抽象方法实现状态流转 vs switch：
         *
         * switch 方式：在每个需要流转的地方写 switch(status) { case CREATED: ... }
         *   - 流转逻辑分散，新增状态要改所有 switch
         *   - 漏改某个 switch 不会报错，运行时才出 bug
         *
         * 抽象方法方式：每个状态自己实现 next()
         *   - 流转逻辑封装在状态内，内聚
         *   - 新增状态：枚举加了新值，必须实现 next()，否则编译失败 → 编译器强制覆盖
         *   - 这是"多态"优于"switch"的典型场景
         *
         * 原理：定义抽象方法的枚举，每个值是枚举的匿名子类实例（OrderStatus$1 等），
         *       各自 override next()，实现不同行为。
         *
         * 💡 这正是"用多态代替条件分支"在枚举场景的体现。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习3 方法 ====================
    static boolean isWeekend(Day day) {
        switch (day) {
            case SATURDAY:
            case SUNDAY:
                return true;
            default:
                return false;
        }
    }
}
