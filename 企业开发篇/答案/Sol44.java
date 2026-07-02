/**
 * 答案与详细讲解：MyBatis
 *
 * 目标：深入浅出、具体易懂，让你快速学会用 MyBatis 写数据访问。
 * 说明：MyBatis 真实运行需框架+数据库，本答案用代码模板 + Java 模拟动态 SQL，
 *       注释对照真实 MyBatis 用法，边看边理解。
 */

import java.util.*;

public class Sol44 {

    // ============ 练习1 的 Mapper 接口（真实 MyBatis 这样定义） ============
    // 注意：只有接口，没有实现类！MyBatis 运行时用动态代理帮你生成实现。
    interface UserMapper {
        // XML 映射版（SQL 写在 UserMapper.xml）
        //   <select id="selectById" resultType="User">SELECT id,name,age FROM users WHERE id=#{id}</select>
        Object selectById(int id);

        // 注解版（SQL 直接写在注解里，简单 SQL 适合）
        // @Select("SELECT * FROM users WHERE name=#{name}")
        Object selectByName(String name);

        // @Insert("INSERT INTO users(name,age) VALUES(#{name},#{age})")
        int insert(Object user);
    }

    // 一个简单的"用户"对象（真实场景是 POJO + Lombok @Data）
    static class User {
        int id; String name; int age;
        public int getId() { return id; }
        public String getName() { return name; }
        public int getAge() { return age; }
        public void setName(String n) { this.name = n; }
        public void setAge(int a) { this.age = a; }
        public String toString() { return "User(" + id + "," + name + "," + age + ")"; }
    }

    public static void main(String[] args) {

        // ==================== 练习1：Mapper 接口与映射 ====================
        System.out.println("========== 练习1 ==========");

        // 真实 MyBatis 用法（概念，需框架+数据库才能跑）：
        // try (SqlSession session = sqlSessionFactory.openSession()) {
        //     UserMapper mapper = session.getMapper(UserMapper.class);  // 拿到代理实现
        //     User u = (User) mapper.selectById(1);                     // 像调普通方法一样查库
        //     System.out.println(u);
        // }
        System.out.println("调用 mapper.selectById(1) → MyBatis 自动执行 SQL 返回 User 对象");

        /*
         * 🔑 一个关键认知：你只写了"接口 + SQL"，MyBatis 怎么把它变成"查库返回对象"？
         *
         * 过程拆解（理解这个就懂 MyBatis 了）：
         *   1. 启动时：MyBatis 读 XML/注解，建立一张映射表
         *        "UserMapper.selectById" → "SELECT id,name,age FROM users WHERE id=?"
         *   2. 调用 mapper.selectById(1) 时：
         *        - MyBatis 用「动态代理」给 UserMapper 接口造了一个假实现
         *          （回想第30课反射的 Proxy.newProxyInstance，原理一样）
         *        - 代理拦截方法调用，根据方法名查映射表，找到对应 SQL
         *        - 把 #{id} 换成 ?（PreparedStatement 参数化，防注入），设参数为 1
         *        - 执行 SQL，拿到 ResultSet
         *        - 把每一行数据"塞进" User 对象（id→setId, name→setName, age→setAge）
         *   3. 返回填好数据的 User 对象
         *
         * 类比：Mapper 接口像"菜单"，SQL 是"厨房配方"，MyBatis 是"服务员"——
         *       你点菜（调方法），服务员去厨房按配方做（执行SQL+映射），端给你成品（对象）。
         *       你不用进厨房（写 JDBC 样板）。
         *
         * 💡 所以 MyBatis 的核心价值：把"查库返回对象"这件重复的事，简化成"写接口+SQL"。
         *    JDBC 那套连接/PreparedStatement/ResultSet/设值/关闭的样板，MyBatis 全包了。
         *
         * 🔑 #{} 参数化：
         *    SELECT * WHERE id = #{id}  →  MyBatis 转成  SELECT * WHERE id = ?  + setInt(1, id)
         *    就是第43课的 PreparedStatement 参数化，MyBatis 自动做。
         *
         * resultType vs resultMap（练习4详讲）：
         *    resultType="User"：列名和属性名一致时自动映射（简单场景）。
         *    resultMap：列名和属性名不一致时手动指定（复杂场景）。
         */


        // ==================== 练习2：#{} vs ${} ====================
        System.out.println("\n========== 练习2 ==========");

        // 模拟"用户输入"——一个恶意字符串
        String evilInput = "Alice' OR '1'='1";
        System.out.println("用户输入: " + evilInput);

        // ❌ ${} 的效果（字符串拼接，危险）
        //   <select>SELECT * FROM users WHERE name = '${name}'</select>
        //   ${name} 被原样替换进去，变成：
        String badSql = "SELECT * FROM users WHERE name = '" + evilInput + "'";
        System.out.println("${} 拼出的 SQL: " + badSql);
        System.out.println("  → WHERE name='Alice' OR '1'='1'  恒真，返回所有用户！这就是注入");

        // ✅ #{} 的效果（参数化，安全）
        //   <select>SELECT * FROM users WHERE name = #{name}</select>
        //   #{} 被转成 ?，参数单独传：
        System.out.println("#{} 转成: SELECT * FROM users WHERE name = ?  + setString(1, \"Alice' OR '1'='1\")");
        System.out.println("  → ' 被转义成普通字符，只查 name 等于这个字面串的行，安全");

        /*
         * 🔑 一句话记住：#{} 是"值"的占位（安全），${} 是"原样拼接"（危险）。
         *
         * 为什么 #{} 能防注入？
         *    #{} 把参数和 SQL 结构分离：
         *    - SQL 结构先确定（WHERE name = ?），? 是占位。
         *    - 参数作为"值"单独传给 PreparedStatement，数据库把 ' 当普通字符，不当 SQL 语法。
         *    所以输入再怎么怪，都只是"name 这个值"，改不了 SQL 结构。
         *    （就是第43课 PreparedStatement 防注入的原理，MyBatis 自动用。）
         *
         * 为什么排序字段不能用 #{}？
         *    ORDER BY #{field}  →  ORDER BY ?  + setString("name")
         *    数据库执行: ORDER BY 'name'  ← 带引号！变成"按字符串常量 'name' 排序"
         *    所有行的排序值都是 'name'（相同），等于没排序！
         *
         *    根本原因：SQL 里"列名"是标识符（不加引号），"值"才加引号。
         *    ? 只能参数化"值"，不能参数化"列名/表名"（它们是 SQL 结构）。
         *    所以 ORDER BY 的字段名只能用 ${} 拼接。
         *
         * ${} 安全用法（必须白名单校验）：
         *    String field = userInput;
         *    Set<String> allowed = Set.of("id", "name", "age", "create_time");
         *    if (!allowed.contains(field)) throw new IllegalArgumentException("非法排序字段");
         *    ORDER BY ${field}   // 校验过才安全
         *
         * 类比：#{} 像填空题（____ 处填答案，答案不影响题目结构），
         *       ${} 像让你改题目本身（你说啥就写啥，能改题目结构 → 危险）。
         *
         * ⚠️ 规则：
         *    - 默认用 #{}（值：查询条件、插入值、更新值）。
         *    - 只在"结构"（表名、列名、排序字段、排序方向）用 ${}，且必须白名单。
         *
         * 💡 这是 MyBatis 安全第一考点，也是面试高频题。
         *
         * 🔑 常见场景速查：
         *    WHERE id = #{id}              ✅ 值，#{}
         *    LIKE CONCAT('%', #{kw}, '%')  ✅ 值，#{}（别用 '%${kw}%' 拼接！）
         *    IN (#{item}) foreach           ✅ 值，#{}（foreach 生成多个 ?）
         *    ORDER BY ${field}             ⚠️ 结构，${} + 白名单
         *    FROM ${tableName}             ⚠️ 结构（分表），${} + 白名单
         *
         * 🔑 MyBatis-Plus 用 LambdaQueryWrapper 自动处理：
         *    w.eq(User::getName, name)   // 自动 #{} 参数化，且类型安全（编译期查列名）
         *    w.orderByDesc(User::getAge) // 列名硬编码在方法引用，安全
         *    避免手写 SQL 字符串，更安全。
         *
         * 🔑 扩展：JPA 对比
         *    JPA createQuery("WHERE name=:name").setParameter("name",v) 参数化（= #{}）
         *    JPA 没有原生 ${}，结构用 Criteria API 构建（类型安全，避免拼接）。
         *    所以 JPA 默认更安全（没有 ${} 这个坑）。
         */


        // ==================== 练习3：动态 SQL ====================
        System.out.println("\n========== 练习3 ==========");

        // 真实 MyBatis XML 动态 SQL（搜索用户，name/age 可选）：
        //   <select id="search" resultType="User">
        //     SELECT * FROM users
        //     <where>
        //       <if test="name != null and name != ''">
        //         AND name LIKE CONCAT('%', #{name}, '%')
        //       </if>
        //       <if test="age != null">
        //         AND age = #{age}
        //       </if>
        //     </where>
        //   </select>

        // 用 Java 模拟这个拼接过程，让你看懂 <where><if> 在干啥
        System.out.println("[模拟] 搜索 name=Alice, age=null:");
        System.out.println("  SQL: " + buildDynamicSQL("Alice", null));
        System.out.println("[模拟] 搜索 name=null, age=20:");
        System.out.println("  SQL: " + buildDynamicSQL(null, 20));
        System.out.println("[模拟] 搜索 name=null, age=null:");
        System.out.println("  SQL: " + buildDynamicSQL(null, null));

        /*
         * 🔑 动态 SQL 解决什么：查询条件不确定时，按条件有没有拼 WHERE。
         *
         * 难点：手动拼 "WHERE ... AND ... AND ..." 会遇到两个问题：
         *   1. 第一个条件前不该有 AND（WHERE AND name=? 语法错）。
         *   2. 没有条件时不该有 WHERE（SELECT * WHERE 语法错）。
         *
         * MyBatis 的 <where> 标签智能处理：
         *   - 有条件时加 WHERE。
         *   - 自动去掉开头的 AND/OR。
         *   - 没条件时整个 WHERE 不出现。
         *   （上面的 buildDynamicSQL 方法就是在模拟这个智能处理。）
         *
         * <if test="...">：
         *   test 是 OGNL 表达式（一种表达式语言），判断条件成立才拼这段 SQL。
         *   name != null and name != '' —— 非空且非空串（空串也排除）。
         *
         * <foreach>（遍历，生成 IN 子句或批量插入）：
         *   SELECT * FROM users WHERE id IN
         *   <foreach collection="ids" item="id" open="(" separator="," close=")">
         *     #{id}
         *   </foreach>
         *   → 生成 IN (?, ?, ?) + 参数列表，参数化安全。
         *   批量插入同理：INSERT VALUES <foreach>(#{u.name})</foreach> → (?,?,...)
         *
         * <choose>/<when>/<otherwise>：类似 switch，匹配第一个满足的。
         * <set>：UPDATE 时智能去末尾逗号（类似 <where> 去开头 AND）。
         *
         * 类比：动态 SQL 像"按需组装"——给你一堆零件（条件），有啥装啥，
         *       <where>/<set> 是"智能接头"，自动处理连接处的语法问题。
         *
         * ⚠️ 易错点：
         *    - test 判断空串：name != null 不够，要 name != null and name != ''。
         *    - 字符串比较：OGNL 单字符比较特殊（test="status == 'Y'.toString()"）。
         *    - 动态拼的是 SQL 结构（WHERE/AND），值仍是 #{} 参数化（安全）。
         *
         * 💡 MyBatis 动态 SQL 底层：
         *    启动时把 <if>/<foreach> 等解析成一棵 SqlNode 树。
         *    执行时遍历这棵树，根据 OGNL 判断，动态拼出最终 SQL + 参数列表。
         *    （buildDynamicSQL 就是手动版的"遍历拼接"。）
         *
         * 🔑 扩展：MyBatis-Plus 的 LambdaQueryWrapper（类型安全动态查询）：
         *    LambdaQueryWrapper<User> w = new LambdaQueryWrapper<>();
         *    w.like(StringUtils.isNotBlank(name), User::getName, name);  // 有值才加条件
         *    w.eq(age != null, User::getAge, age);
         *    List<User> list = mapper.selectList(w);
         *    方法引用 User::getName 编译期检查列名，重构友好，比 XML 字符串安全。
         *
         * 🔑 扩展：JPA 的 Criteria API / Specification 也是类型安全动态查询，
         *    思路类似（条件对象 → 拼查询），但 API 更繁琐，国内少用。
         */


        // ==================== 练习4：结果映射 ====================
        System.out.println("\n========== 练习4 ==========");

        // 问题：数据库列名是下划线（user_name, create_time），
        //       Java 属性是驼峰（userName, createTime），对不上怎么办？

        // 三种解法：
        // 方式1：开启驼峰自动映射（推荐，零配置）
        //   application.yml: mybatis.configuration.map-underscore-to-camel-case=true
        //   user_name → userName 自动映射，啥都不用写。
        //   MyBatis-Plus 默认开启。

        // 方式2：resultMap 显式映射（复杂场景）
        //   <resultMap id="userMap" type="User">
        //     <id property="id" column="id"/>                       主键
        //     <result property="userName" column="user_name"/>      列→属性
        //   </resultMap>
        //   <select id="select" resultMap="userMap">SELECT id, user_name FROM users</select>

        // 方式3：SQL 别名（改 SQL，少用）
        //   SELECT user_name AS userName FROM users  → resultType="User" 自动映射

        System.out.println("三种映射方式见注释（驼峰自动映射最常用）");

        /*
         * 🔑 为什么列名和属性名会不一致？
         *    数据库习惯：下划线（user_name, create_time）。
         *    Java 习惯：驼峰（userName, createTime）。
         *    这是两种命名风格的冲突。
         *
         * 三种解法怎么选：
         *    驼峰自动映射：90% 场景，一行配置搞定（map-underscore-to-camel-case=true）。
         *    resultMap：复杂映射（多表 JOIN 映射到嵌套对象、列名特殊）。
         *    SQL 别名：临时改，不推荐（SQL 和映射耦合，改 SQL 麻烦）。
         *
         * resultMap 的杀手锏——关联映射（多表 JOIN 一次查）：
         *   <resultMap id="userWithAddr" type="User">
         *     <id property="id" column="id"/>
         *     <result property="name" column="name"/>
         *     <association property="address" javaType="Address">    一对一
         *       <result property="city" column="addr_city"/>
         *     </association>
         *     <collection property="orders" ofType="Order">          一对多
         *       <result property="id" column="order_id"/>
         *     </collection>
         *   </resultMap>
         *   SELECT u.*, a.addr_city, o.order_id FROM users u
         *   LEFT JOIN address a ON ... LEFT JOIN orders o ON ...
         *   一次 JOIN 查出用户+地址+订单，映射到嵌套对象。
         *
         * 类比：resultMap 像"翻译表"——告诉 MyBatis 数据库这列对应 Java 那个属性。
         *       简单的（同名或驼峰）自动翻译，复杂的（嵌套、别名）手动指定翻译表。
         *
         * ⚠️ N+1 陷阱（MyBatis 最常见性能问题）：
         *    User 关联 Address，用懒加载：
         *    查 100 个 User → 每个 User.getAddress() 触发查 Address → 101 次 SQL！
         *    解法：用 JOIN + resultMap 一次查（resultMap 配 association）。
         *    N+1 是 ORM 通病，务必用 JOIN 或批量加载避免。
         *
         * 💡 生产实践：驼峰映射 + 复杂场景 resultMap，覆盖绝大多数。
         *    只查部分字段用 DTO（投影），避免大 Entity 全字段。
         */


        // ==================== 练习5：分页 ====================
        System.out.println("\n========== 练习5 ==========");

        // PageHelper 用法（ThreadLocal 传分页参数，拦截器改 SQL）：
        //   PageHelper.startPage(2, 10);           // 第2页，每页10条
        //   List<User> list = mapper.selectAll(); // 这条查询被自动加 LIMIT
        //   PageInfo<User> info = new PageInfo<>(list);  // 含总数、总页数

        // 模拟给 SQL 加 LIMIT
        System.out.println("[模拟] 原始: SELECT * FROM users");
        System.out.println("[模拟] 分页: " + addLimit("SELECT * FROM users", 2, 10));
        System.out.println("  → LIMIT 10 OFFSET 10：跳过前10条，取10条（第2页）");

        /*
         * 🔑 PageHelper 怎么"自动"加分页的？
         *
         * 原理（MyBatis 插件机制）：
         *   1. startPage(2,10) 把"页码、每页数"存进 ThreadLocal（当前线程的临时存储）。
         *   2. 你调用 mapper.selectAll()，MyBatis 执行 SQL。
         *   3. PageHelper 是个「拦截器」（插件），拦在 SQL 执行前：
         *      - 从 ThreadLocal 拿分页参数。
         *      - 把 SQL 改写：原 SQL + " LIMIT 10 OFFSET 10"。
         *      - 还额外执行一条 "SELECT COUNT(*)" 算总数。
         *   4. 返回分页数据 + 总数（PageInfo 含总数、总页数等）。
         *
         * 类比：PageHelper 像"快递分拣员"——你只管寄包裹（调查询），
         *       分拣员在传送带（拦截器）上自动帮你贴标签（加 LIMIT）、称重（count）。
         *       你不用自己改 SQL。
         *
         * 🔑 深分页问题（性能坑）：
         *    LIMIT 100000, 10：跳过10万条取10条，数据库要扫描10万行再丢弃，慢！
         *    解决：用 Keyset 分页（游标）：
         *      WHERE id > 上次最后一条id ORDER BY id LIMIT 10
         *      利用索引直接定位，不用扫描跳过。适合"下一页"场景（不能跳页）。
         *
         * ⚠️ 注意：
         *    - startPage 必须紧跟查询（ThreadLocal 用一次就清，隔远了会失效）。
         *    - count 查询额外开销，大表 count(*) 慢（可估算或缓存总数）。
         *    - 深分页用 Keyset 优化。
         *
         * 💡 MyBatis-Plus 自带分页插件（PaginationInnerInterceptor），配置后：
         *    IPage<User> page = mapper.selectPage(new Page<>(2,10), wrapper);
         *    用法类似 PageHelper，国内常用。
         *
         * 🔑 扩展：分页必须排序（否则每页顺序不定）。
         *    排序字段有重复值时，加次排序字段（ORDER BY create_time, id）保证稳定，
         *    否则分页可能漏/重数据。
         *
         * 🔑 扩展：接口要限制最大 size（防 ?size=1000000 拖库）和最大页数（防深分页扫描）。
         */


        // ==================== 练习6：综合 - 动态 SQL 构建器 ====================
        System.out.println("\n========== 练习6 ==========");

        // 用链式构建器模拟 MyBatis 动态 SQL 的拼接过程
        String sql = new SqlBuilder()
                .select("id", "name", "age")
                .from("users")
                .where("age > ?", 18)            // 有条件就加
                .where("name LIKE ?", "%Ali%")
                .in("id", Arrays.asList(1, 2, 3)) // 生成 IN (?,?,?)
                .orderBy("id DESC")
                .getSql();
        System.out.println("构建的 SQL: " + sql);
        System.out.println("参数列表: " + new SqlBuilder()
                .where("age > ?", 18).in("id", Arrays.asList(1,2,3)).getParams());

        /*
         * 🔑 这个练习让你"亲手"实现一遍 MyBatis 动态 SQL 的核心逻辑。
         *
         * SqlBuilder 做了什么：
         *   - 链式调用收集 select/from/where/in/orderBy。
         *   - where 条件用 ? + 参数列表（参数化，防注入）。
         *   - in 生成 IN (?, ?, ?)（有几个值几个 ?）。
         *   - 最后 getSql 拼出完整 SQL，getParams 给参数列表。
         *
         * 对应 MyBatis：
         *   <select> → select/from
         *   <if>/<where> → where（条件动态加，处理开头 AND）
         *   <foreach> → in（遍历生成 ? 列表）
         *
         * MyBatis 底层比这个复杂：
         *   1. 解析 XML 构建 SqlNode 树（<if>/<foreach> 是节点）。
         *   2. 执行时遍历树，用 OGNL 判断条件，动态拼 SQL + 收集参数。
         *   3. 生成最终 SQL（含 ?）+ 参数列表，交给 PreparedStatement 执行。
         *   （SqlBuilder 就是手动版的"遍历拼接"。）
         *
         * 类比：SqlBuilder 像乐高积木——你挑需要的零件（select/where/in）拼起来，
         *       最终得到一个完整作品（SQL）。MyBatis 用 XML 标签帮你拼同样的东西。
         *
         * 💡 理解这个原理后，你能：
         *   - 看懂 MyBatis 动态 SQL（它就是条件拼接）。
         *   - 用 MyBatis-Plus 的 QueryWrapper（链式构建，类型安全）。
         *   - 理解 JPA Criteria API（也是条件对象构建查询）。
         *
         * 🔑 扩展：生产别自己写 SQL 构建器，用成熟的：
         *   - MyBatis XML 动态 SQL（灵活，国内主流）
         *   - MyBatis-Plus LambdaQueryWrapper（类型安全，重构友好）
         *   - JOOQ（编译期类型安全的 SQL DSL，最强但学习成本）
         *   它们底层都是"条件拼接 + 参数化"，只是 API 不同。
         *
         * 🔑 总结 MyBatis 核心（一图记忆）：
         *   接口 + 映射(SQL) → MyBatis 代理执行 → 返回对象
         *      #{}} 值参数化（安全），${} 结构拼接（慎用+白名单）
         *      动态 SQL：<if>/<where>/<foreach> 按需拼
         *      映射：驼峰自动 / resultMap 复杂
         *      分页：PageHelper/MP 插件拦截改 SQL
         *      缓存：一级(Session)/二级(Mapper)，生产用 Redis
         *      避免：N+1（用 JOIN）
         *
         * 至此 MyBatis 核心讲完。下节课 Maven。
         * 记住：MyBatis = "你写 SQL，它管样板"，SQL 可控是它比 JPA 强的地方。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ============ 练习3 动态 SQL 拼接（模拟 <where><if>） ============
    static String buildDynamicSQL(String name, Integer age) {
        List<String> conditions = new ArrayList<>();
        if (name != null && !name.isEmpty()) conditions.add("name LIKE ?");
        if (age != null) conditions.add("age = ?");

        if (conditions.isEmpty()) return "SELECT * FROM users";   // 无条件，无 WHERE
        // join 用 AND，前面加 WHERE（模拟 <where> 智能处理开头 AND）
        return "SELECT * FROM users WHERE " + String.join(" AND ", conditions);
    }

    // ============ 练习5 加 LIMIT ============
    static String addLimit(String sql, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return sql + " LIMIT " + pageSize + " OFFSET " + offset;
    }

    // ============ 练习6 SqlBuilder ============
    static class SqlBuilder {
        private String selectClause = "*";
        private String fromClause = "";
        private final List<String> wheres = new ArrayList<>();
        private final List<Object> params = new ArrayList<>();
        private String orderBy = "";

        SqlBuilder select(String... cols) { selectClause = String.join(", ", cols); return this; }
        SqlBuilder from(String table) { fromClause = table; return this; }
        SqlBuilder where(String condition, Object param) {
            wheres.add(condition); params.add(param); return this;
        }
        SqlBuilder in(String col, List<?> values) {
            String placeholders = String.join(",", values.stream().map(v -> "?").toList());
            wheres.add(col + " IN (" + placeholders + ")");
            params.addAll(values);
            return this;
        }
        SqlBuilder orderBy(String o) { orderBy = o; return this; }

        String getSql() {
            StringBuilder sql = new StringBuilder("SELECT ").append(selectClause)
                    .append(" FROM ").append(fromClause);
            if (!wheres.isEmpty()) sql.append(" WHERE ").append(String.join(" AND ", wheres));
            if (!orderBy.isEmpty()) sql.append(" ORDER BY ").append(orderBy);
            return sql.toString();
        }
        List<Object> getParams() { return params; }
    }
}
