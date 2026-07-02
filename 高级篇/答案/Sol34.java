/**
 * 答案与详细讲解：Optional
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.Optional;

public class Sol34 {

    // 练习4/6 嵌套类
    static class User {
        Address address;
        User(Address a) { address = a; }
        Optional<Address> getAddressOpt() { return Optional.ofNullable(address); }
    }
    static class Address {
        City city;
        Address(City c) { city = c; }
        Optional<City> getCityOpt() { return Optional.ofNullable(city); }
    }
    static class City {
        String name;
        City(String n) { name = n; }
        Optional<String> getNameOpt() { return Optional.ofNullable(name); }
    }

    static Optional<User> getUserOpt() {
        return Optional.ofNullable(new User(new Address(new City("北京"))));
    }

    public static void main(String[] args) {

        // ==================== 练习1：创建与取值 ====================
        System.out.println("========== 练习1 ==========");
        Optional<String> o1 = Optional.of("hello");
        Optional<String> o2 = Optional.ofNullable(null);
        Optional<String> o3 = Optional.empty();
        System.out.println("o1 有值? " + o1.isPresent());   // true
        System.out.println("o2 有值? " + o2.isPresent());   // false
        System.out.println("o2 orElse: " + o2.orElse("默认"));   // 默认
        System.out.println("o3 orElse: " + o3.orElse("空"));      // 空
        // Optional<String> bad = Optional.of(null);  // ❌ NPE：of 不接受 null

        /*
         * 📚 Optional 创建：
         *
         * of(value)：值必须非 null，传 null 立即抛 NPE（fail-fast，尽早暴露）。
         * ofNullable(value)：允许 null，null 转 empty。
         * empty()：直接创建空的。
         *
         * of(null) vs ofNullable(null)：
         *    of(null) → 抛 NPE（要求你明确"不该为 null"时用，传 null 是 bug，立即暴露）。
         *    ofNullable(null) → 返回 empty（值可能 null 时用，安全转空）。
         *
         * 选择：
         *    确定非 null（如常量、已校验值）→ of（失败快）。
         *    可能 null（如外部输入、查询结果）→ ofNullable。
         *
         * orElse(默认)：空时返回默认值。
         *    注意：默认值总是计算（即使 Optional 有值），昂贵默认用 orElseGet。
         *
         * ⚠️ 陷阱：
         *    - get() 空时抛 NoSuchElementException，和 null 一样危险，避免直接用。
         *    - orElse(默认) 的默认值即使有值也计算，方法调用昂贵时用 orElseGet。
         */


        // ==================== 练习2：isPresent + ifPresent ====================
        System.out.println("\n========== 练习2 ==========");
        Optional<String> opt = Optional.ofNullable(System.getProperty("nonexistent.prop"));
        // ifPresent：有值才执行（最推荐）
        opt.ifPresent(v -> System.out.println("有值: " + v));
        // isPresent + get：不推荐（退化成 if-null 判空）
        if (opt.isPresent()) {
            System.out.println(opt.get());
        } else {
            System.out.println("无值");
        }

        /*
         * 📚 判断与执行：
         *
         * isPresent()：返回 boolean（有值？）。
         * isEmpty()：JDK 11+，与 isPresent 相反。
         * ifPresent(Consumer)：有值才执行，最推荐（无值安全跳过）。
         *
         * 为什么 get() 不推荐？
         *    get() 空时抛 NoSuchElementException。
         *    如果用 isPresent + get，等于退化成 if (x != null) use(x)，没发挥 Optional 优势。
         *    且容易忘 isPresent 直接 get。
         *
         * 推荐方式（按场景）：
         *    - 有值处理、无值忽略 → ifPresent(action)
         *    - 有值/无值分别处理 → ifPresentOrElse(action, emptyAction)（JDK 9+）
         *    - 取值带默认 → orElse/orElseGet
         *    - 链式转换 → map/flatMap
         *
         * ⚠️ get() 唯一合理场景：确定有值（如刚 of 创建）且想取值，
         *    或测试代码。生产代码避免。
         *
         * 💡 Optional 的价值在于"逼你处理空"，用 isPresent+get 等于没逼，
         *    用 ifPresent/orElse/map 才发挥了价值。
         */


        // ==================== 练习3：map 链式 ====================
        System.out.println("\n========== 练习3 ==========");
        Optional<String> so = Optional.of("Hello");
        int len = so.map(String::toUpperCase)       // Optional<String> → Optional<String>
                    .map(String::length)             // → Optional<Integer>
                    .orElse(0);                      // 取值，空则0
        System.out.println("长度: " + len);          // 5

        // 空的链式也安全
        Optional<String> empty = Optional.empty();
        int len2 = empty.map(String::length).orElse(0);   // 0，不抛异常
        System.out.println("空的: " + len2);

        /*
         * 📚 map 链式转换：
         *
         * map(fn)：有值则 fn 应用到值，返回新 Optional；空则保持空。
         *    类似 Stream.map，但对 Optional 是"有值才转换，空则透传空"。
         *
         * 链式优势：
         *    多步转换，任一步骤值为空，整个链安全返回空，不抛 NPE。
         *    传统写法每步都要判空，Optional.map 自动处理。
         *
         * map 自动包装：
         *    fn 返回普通值 R，map 返回 Optional<R>。
         *    若 fn 返回 Optional<R>，用 map 会得到 Optional<Optional<R>>（嵌套），
         *    此时用 flatMap 拆平。
         *
         * ⚠️ 陷阱：
         *    - map 的 fn 返回 null → 结果是 empty（不是 Optional.of(null)，null 被吞）。
         *      这是特性（fn 返回 null 视为"无值"），但可能困惑。
         *    - 链太长可读性下降，适当封装。
         *
         * 💡 map 是 Optional 替代 if-null 判空的核心工具。
         *    user.map(User::getName).map(String::toUpperCase).orElse("")
         *    替代了 if(user!=null && user.getName()!=null)...
         */


        // ==================== 练习4：flatMap ====================
        System.out.println("\n========== 练习4 ==========");
        // getUserOpt 返回 Optional<User>，User.getNameOpt 返回 Optional<String>
        Optional<String> name = getUserOpt()
                .flatMap(User::getAddressOpt)    // 返回 Optional 的方法用 flatMap
                .flatMap(Address::getCityOpt)
                .flatMap(City::getNameOpt);
        System.out.println("城市名: " + name.orElse("未知"));

        /*
         * 📚 flatMap 扁平化：
         *
         * 当方法本身返回 Optional 时，用 flatMap 避免嵌套：
         *    Optional<User> → map(u -> u.getNameOpt()) → Optional<Optional<String>>（嵌套！）
         *    Optional<User> → flatMap(u -> u.getNameOpt()) → Optional<String>（扁平）
         *
         * 类比：
         *    Stream.map 会嵌套 Stream<Stream>，flatMap 拆平。
         *    CF thenApply 嵌套 CF<CF>，thenCompose 拆平。
         *    Optional.map 嵌套 Opt<Opt>，flatMap 拆平。
         *    思想一致：返回同类型时用 flat 版避免嵌套。
         *
         * 本例：User/Address/City 的 getter 返回 Optional（推荐：可空返回值用 Optional），
         *    串联用 flatMap，任一为空整个链返回空，安全。
         *
         * ⚠️ 何时用 map vs flatMap：
         *    fn 返回普通值 → map（自动包装）
         *    fn 返回 Optional → flatMap（拆平）
         *
         * 💡 链式访问嵌套对象是 Optional 的经典场景，
         *    替代层层 if != null，更声明式、更安全。
         *
         * 注意：getter 返回 Optional 是一种设计风格（表示可空返回值）。
         *    不是所有 getter 都该返回 Optional，确定非空直接返回值。
         */


        // ==================== 练习5：filter ====================
        System.out.println("\n========== 练习5 ==========");
        Optional<Integer> nopt = Optional.of(5);
        Optional<Integer> big = nopt.filter(n -> n > 3);     // 5>3，保留
        Optional<Integer> huge = nopt.filter(n -> n > 10);   // 5>10 不满足，变 empty
        System.out.println(">3: " + big.orElse(-1));           // 5
        System.out.println(">10: " + huge.orElse(-1));          // -1

        /*
         * 📚 filter 过滤：
         *
         * filter(谓词)：值满足谓词则保留，不满足则变 empty。
         *    有值且满足 → 原 Optional
         *    有值不满足 → empty
         *    空 → 保持空
         *
         * 应用：条件取值
         *    Optional.of(age).filter(a -> a >= 18).ifPresent(a -> 允许访问);
         *    只有满足条件才处理，否则空跳过。
         *
         * 与 Stream.filter 区别：
         *    Stream.filter：过滤流中多个元素（一对多剩若干）。
         *    Optional.filter：单一值，要么保留要么变空（一对一剩0或1）。
         *
         * 链式组合：
         *    opt.map(transform).filter(condition).orElse(default)
         *    转换→过滤→取默认，声明式流水。
         *
         * ⚠️ filter 不改变值，只决定保留或丢弃。
         *
         * 💡 Optional 的 map/filter 组合像 Stream 的子集（单元素流）。
         *    实际上 Optional 可视为"最多一个元素的 Stream"。
         */


        // ==================== 练习6：综合 - 嵌套链式 ====================
        System.out.println("\n========== 练习6 ==========");
        // 完整用户为 null
        System.out.println("完整: " + getCityName(new User(new Address(new City("上海")))));   // 上海
        System.out.println("user空: " + getCityName(null));                                     // 未知城市
        System.out.println("city空: " + getCityName(new User(new Address(null))));              // 未知城市

        /*
         * 📚 综合：嵌套对象的 Optional 链式访问
         *
         * getCityName(user)：
         *    Optional.ofNullable(user)          // user 可能 null
         *        .flatMap(User::getAddressOpt)   // Address 可能 null
         *        .flatMap(Address::getCityOpt)   // City 可能 null
         *        .flatMap(City::getNameOpt)       // name 可能 null
         *        .orElse("未知城市")              // 任一为空都安全返回默认
         *
         * 传统 if 判空 vs Optional 链式：
         *    传统：
         *       String name = "未知城市";
         *       if (user != null && user.address != null && user.address.city != null && user.address.city.name != null)
         *           name = user.address.city.name;
         *    冗长、易漏判、可读性差。
         *
         *    Optional 链式：
         *       一行声明式表达"层层取值，任一空给默认"。
         *       类型安全、不可漏、可读性好。
         *
         * 关键设计：getter 返回 Optional（getAddressOpt 等）。
         *    这样链式用 flatMap 串联，避免嵌套 Optional。
         *    若 getter 返回普通值，用 map（会自动包装）。
         *
         * 适用场景：
         *    - 嵌套 DTO 取值（JSON 反序列化的多层对象）
         *    - 链式查询（user→profile→address→city）
         *    - 配置读取（config→db→pool→size）
         *
         * ⚠️ 注意：
         *    - getter 返回 Optional 是设计选择，非强制。
         *      确定非空的 getter 直接返回值更简单。
         *    - Optional 用于方法返回值，不用作字段（不可序列化、占内存）。
         *    - 内部用 null 字段，对外 getter 返回 Optional（封装）。
         *
         * 💡 Optional 的真正价值在链式访问和显式空处理，
         *    用好大幅减少 NPE 和判空样板代码。
         *    但别滥用（字段/参数/集合别用），否则增加复杂度无收益。
         *
         * 对比 Kotlin：Kotlin 用 user?.address?.city?.name ?: "未知"
         *    ?. 安全调用 + ?: elvis 运算符，编译期保证，比 Java Optional 更简洁。
         *    Java Optional 是运行时工具，Kotlin 是类型系统特性。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    static String getCityName(User user) {
        return Optional.ofNullable(user)
                .flatMap(User::getAddressOpt)
                .flatMap(Address::getCityOpt)
                .flatMap(City::getNameOpt)
                .orElse("未知城市");
    }
}
