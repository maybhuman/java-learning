/**
 * 答案与详细讲解：JDBC
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 * 说明：JDBC 真实运行需数据库+驱动，本答案用完整代码模板，实数据库调用用 try-catch 包裹
 */

import java.sql.*;

public class Sol43 {

    // 连接配置（需真实数据库才能连）
    static final String URL = "jdbc:mysql://localhost:3306/test?useSSL=false&serverTimezone=UTC";
    static final String USER = "root";
    static final String PWD = "123456";

    public static void main(String[] args) {

        // ==================== 练习1：连接与查询 ====================
        System.out.println("========== 练习1 ==========");
        try {
            queryUser(100);
        } catch (SQLException e) {
            System.out.println("数据库连接失败（需 MySQL+驱动）: " + e.getMessage());
        }

        /*
         * 📚 JDBC 连接与查询（完整模板）：
         *
         * 三层 try-with-resources（Connection / PreparedStatement / ResultSet）：
         *    try (Connection conn = DriverManager.getConnection(url, user, pwd);
         *         PreparedStatement ps = conn.prepareStatement("SELECT id,name FROM users WHERE id=?")) {
         *        ps.setInt(1, 100);   // 设置参数（1 开始）
         *        try (ResultSet rs = ps.executeQuery()) {
         *            while (rs.next()) {   // 遍历结果
         *                int id = rs.getInt("id");
         *                String name = rs.getString("name");
         *            }
         *        }
         *    }
         *
         * 为什么 try-with-resources？
         *    Connection/Statement/ResultSet 都 AutoCloseable。
         *    不关闭 → 连接泄漏，连接池耗尽，数据库连接数满。
         *    try-with-resources 自动 close（即使异常也关），杜绝泄漏。
         *    传统 try-finally 手动 close 易漏（finally 里 close 又可能抛异常）。
         *
         * PreparedStatement：
         *    预编译 SQL，? 占位，setXxx 设置参数。
         *    setInt(1, v)：第1个参数（1 开始，不是0）。
         *    参数化 → 防注入（见练习2）。
         *
         * ResultSet：
         *    executeQuery 返回查询结果。
         *    rs.next() 移动到下一行（初始在第一行前）。
         *    rs.getXxx("列名") 或 getXxx(列序号) 取值。
         *    游标式，next 遍历所有行。
         *
         * URL 参数：
         *    jdbc:mysql://host:port/db
         *    useSSL=false：不强制 SSL（开发环境）。
         *    serverTimezone=UTC：时区（避免时区报错）。
         *    characterEncoding=utf8：编码（中文）。
         *
         * ⚠️ 本例无真实数据库会抛 SQLException（连接失败），try-catch 友好提示。
         *    生产有连接池 + 数据库。
         *
         * 💡 JDBC 是数据库访问底层，生产用 MyBatis/JPA 封装（少样板）。
         *
         * 扩展：executeQuery 查询返回 ResultSet，executeUpdate 增删改返回影响行数。
         */


        // ==================== 练习2：防注入对比 ====================
        System.out.println("\n========== 练习2 ==========");
        // 模拟用户输入（恶意）
        String userInput = "Alice' OR '1'='1";
        System.out.println("恶意输入: " + userInput);

        // ❌ Statement 拼接（注入风险）
        String badSql = "SELECT * FROM users WHERE name = '" + userInput + "'";
        System.out.println("拼接 SQL: " + badSql);
        // 实际执行：SELECT * FROM users WHERE name = 'Alice' OR '1'='1'
        // '1'='1' 恒真 → 返回所有用户！敏感数据泄露。

        // ✅ PreparedStatement 参数化（防注入）
        try {
            demoPreparedStatement(userInput);
        } catch (SQLException e) {
            System.out.println("（防注入演示需数据库，逻辑见注释）");
        }

        /*
         * 📚 SQL 注入与 PreparedStatement：
         *
         * SQL 注入原理：
         *    用户输入含 SQL 特殊字符（' -- ; 等），拼接进 SQL 改变结构。
         *    输入 "Alice' OR '1'='1"：
         *    原意查 name=Alice，拼接后：
         *    SELECT * FROM users WHERE name = 'Alice' OR '1'='1'
         *    '1'='1' 恒真 → WHERE 恒真 → 返回所有用户！
         *
         *    更危险：输入 "'; DROP TABLE users; --" 可删表。
         *
         * PreparedStatement 为什么能防注入？
         *    1. 预编译：SQL 结构先编译（? 占位），结构固定。
         *    2. 参数转义：setString 的值被转义，' 变 \'（或参数化传输，不当 SQL 一部分）。
         *    3. 输入 "Alice' OR '1'='1" 作为整体字符串值传入：
         *       SELECT * FROM users WHERE name = 'Alice\' OR \'1\'=\'1'
         *       只查 name 等于这个字面串的行，不改变 SQL 结构。
         *
         *    本质：参数与 SQL 结构分离。输入只能是"值"，不能改变"SQL 结构"。
         *
         * Statement vs PreparedStatement：
         *    Statement：SQL 字符串拼接，输入可改变结构 → 注入。
         *    PreparedStatement：参数化，输入只是值 → 安全。
         *    永远用 PreparedStatement！
         *
         * 即使无用户输入（如固定 SQL），PreparedStatement 也更好（预编译缓存，性能略好）。
         *
         * ⚠️ 注意：
         *    - PreparedStatement 防注入前提是参数化（?），不是 prepareStatement(拼接字符串)。
         *      错误：prepareStatement("SELECT * WHERE name='" + input + "'")  仍注入！
         *      正确：prepareStatement("SELECT * WHERE name=?"); setString(1, input)
         *    - LIKE 模糊查询也要参数化：
         *      ps.setString(1, "%" + keyword + "%")  而非拼接到 SQL。
         *    - IN 子句需动态构建占位符（? 数量等于参数数），或用其他方式。
         *
         * 💡 这是数据库安全第一原则：永远参数化，永不拼接用户输入。
         *
         * 扩展：ORM（MyBatis）用 #{} 参数化（防注入），${} 是拼接（注入风险，慎用）。
         *    MyBatis #{name} → PreparedStatement ?（安全）
         *    MyBatis ${name} → 字符串拼接（危险，仅用于表名/列名等非值场景）
         *
         * 防注入还要：
         *    - 最小权限：数据库用户只给必要权限（别 root）。
         *    - 输入校验：白名单校验（类型/长度/格式）。
         *    - WAF：Web 应用防火墙过滤恶意请求。
         *
         * 扩展：ORM 默认参数化，但手写 SQL/原生查询仍需注意。
         *    JPA：createQuery 参数化，createNativeQuery 也用参数。
         */


        // ==================== 练习3：增删改 ====================
        System.out.println("\n========== 练习3 ==========");
        try {
            int rows = insertUser("Bob", 30);
            System.out.println("插入影响行数: " + rows);
        } catch (SQLException e) {
            System.out.println("（增删改演示需数据库，逻辑见注释）");
        }

        /*
         * 📚 增删改（executeUpdate）：
         *
         * INSERT：
         *    PreparedStatement ps = conn.prepareStatement(
         *        "INSERT INTO users(name, age) VALUES(?, ?)");
         *    ps.setString(1, "Bob");
         *    ps.setInt(2, 30);
         *    int rows = ps.executeUpdate();   // 返回影响行数
         *
         * UPDATE：
         *    "UPDATE users SET age=? WHERE name=?"
         *    setInt(1, 31); setString(2, "Bob");
         *    executeUpdate();
         *
         * DELETE：
         *    "DELETE FROM users WHERE id=?"
         *    setInt(1, id);
         *    executeUpdate();
         *
         * executeUpdate：
         *    执行 INSERT/UPDATE/DELETE，返回影响行数（int）。
         *    也可执行无返回结果的 DDL（CREATE/DROP TABLE）。
         *
         * executeQuery：查询，返回 ResultSet。
         * execute：通用（可返回多结果集，少用）。
         *
         * 获取自增主键：
         *    prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
         *    ps.executeUpdate();
         *    ResultSet keys = ps.getGeneratedKeys();
         *    keys.next(); long id = keys.getLong(1);
         *
         * ⚠️ 注意：
         *    - 检查返回行数（0 表示无匹配，可能逻辑错误）。
         *    - 增删改在事务中（批量操作需原子性）。
         *    - 批量插入用 addBatch（见练习6）。
         *
         * 💡 生产用 MyBatis：
         *    @Insert("INSERT INTO users(name,age) VALUES(#{name},#{age})")
         *    int insert(User user);   // 自动参数化，返回影响行数
         *    少样板，但底层就是 JDBC executeUpdate。
         *
         * 扩展：乐观锁
         *    UPDATE users SET age=?, version=version+1 WHERE id=? AND version=?
         *    返回0 → 版本不匹配（被他人改过）→ 重试或报错。
         *    version 字段防并发覆盖。
         *
         * 扩展：软删除
         *    不真 DELETE，UPDATE deleted=true。
         *    保留数据，可恢复，审计。
         *    查询加 WHERE deleted=false。
         */


        // ==================== 练习4：事务（转账） ====================
        System.out.println("\n========== 练习4 ==========");
        try {
            transfer(1, 2, 100);
        } catch (SQLException e) {
            System.out.println("（事务演示需数据库，逻辑见注释）");
        }

        /*
         * 📚 事务管理（转账示例）：
         *
         * try (Connection conn = DriverManager.getConnection(...)) {
         *     conn.setAutoCommit(false);   // 关闭自动提交，开启事务
         *     try {
         *         // 操作1：扣款
         *         update(conn, "UPDATE account SET balance=balance-? WHERE id=?", amount, from);
         *         // 操作2：加款
         *         update(conn, "UPDATE account SET balance=balance+? WHERE id=?", amount, to);
         *         conn.commit();   // 全成功，提交
         *     } catch (Exception e) {
         *         conn.rollback();   // 任一失败，回滚（操作1也撤销）
         *     }
         * }
         *
         * 事务特性（ACID）：
         *    Atomicity 原子性：全成功或全回滚（转账两步要么都成要么都不成）。
         *    Consistency 一致性：转账前后总额不变。
         *    Isolation 隔离性：并发事务互不干扰（隔离级别）。
         *    Durability 持久性：提交后持久（断电不丢）。
         *
         * setAutoCommit(false)：
         *    JDBC 默认自动提交（每条 SQL 一个事务，立即生效）。
         *    手动事务：setAutoCommit(false)，多条 SQL 在一个事务，commit 提交。
         *
         * 为什么不回滚会出问题？
         *    转账：扣款成功 + 加款失败。
         *    不回滚：扣款已生效（autoCommit 或忘记 rollback），加款没成 → 钱少了！
         *    回滚：扣款也撤销，恢复原状，数据一致。
         *
         *    事务保证：要么都成功（commit），要么都失败（rollback），不出现中间状态。
         *
         * 隔离级别：
         *    READ_UNCOMMITTED：读未提交（脏读）。
         *    READ_COMMITTED：读已提交（Oracle/PG 默认，防脏读）。
         *    REPEATABLE_READ：可重复读（MySQL 默认，防脏读+不可重复读）。
         *    SERIALIZABLE：串行化（最严格，性能差，防所有并发问题）。
         *    conn.setTransactionIsolation(level)。
         *
         *    并发问题：脏读、不可重复读、幻读，隔离级别递增解决。
         *
         * ⚠️ 注意：
         *    - setAutoCommit(false) 后必须 commit 或 rollback，否则事务挂起。
         *    - 连接归还连接池前要结束事务（commit/rollback），否则影响下次借出。
         *    - 异常一定 rollback（finally 或 try-catch）。
         *    - 长事务占锁，影响并发，尽快提交。
         *
         * 💡 Spring @Transactional：
         *    @Transactional 注解自动管理事务（AOP 开启/提交/回滚）。
         *    异常自动 rollback（默认 RuntimeException）。
         *    事务传播行为（REQUIRED/REQUIRES_NEW 等）。
         *    见框架篇 62 课。
         *
         * 扩展：分布式事务
         *    跨库事务（如订单库+账户库）。
         *    XA（两阶段提交，重）、TCC（补偿）、Saga（长事务）、Seata。
         *    见实战项目2 电商。
         *
         * 扩展：保存点 Savepoint
         *    部分回滚：conn.setSavepoint()，rollback(savepoint) 回滚到保存点而非全部。
         *    用于事务内分阶段处理。
         *
         * 扩展：Spring 事务传播
         *    REQUIRED（默认）：加入当前事务。
         *    REQUIRES_NEW：新开事务（挂起当前）。
         *    NESTED：嵌套事务（保存点实现）。
         *    见框架篇 62 课。
         */


        // ==================== 练习5：连接池 ====================
        System.out.println("\n========== 练习5 ==========");
        // 连接池配置（需 HikariCP 依赖 + 数据库）
        /*
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(URL);
        config.setUsername(USER);
        config.setPassword(PWD);
        config.setMaximumPoolSize(10);          // 最大连接数
        config.setMinimumIdle(2);               // 最小空闲
        config.setConnectionTimeout(30000);     // 获取连接超时
        config.setIdleTimeout(600000);          // 空闲连接超时
        HikariDataSource ds = new HikariDataSource(config);

        try (Connection conn = ds.getConnection()) {   // 从池借连接
            // 用 conn 操作
        }   // close 归还连接（不真关）
        ds.close();   // 关闭池
        */
        System.out.println("(连接池需 HikariCP 依赖，用法见注释)");

        /*
         * 📚 连接池（HikariCP）：
         *
         * 为什么用连接池？
         *    裸 DriverManager.getConnection：每次建物理连接（TCP+认证），很贵（几十 ms）。
         *    连接池：预建一批连接，getConnection 借出，close 归还，复用。
         *    避免频繁建连，大幅提升性能。
         *
         * HikariCP（推荐）：
         *    性能最优（字节码优化、精简设计），Spring Boot 默认。
         *    config 配置 url/user/pwd/池大小/超时。
         *    getConnection 借连接，close 归还。
         *
         * 关键参数：
         *    maximumPoolSize：最大连接数（核心，按并发调）。
         *       太大：数据库压力大（数据库连接数有限）。
         *       太小：请求等待连接。
         *       经验：CPU 密集小，IO 密集大；参考公式（HikariCP 官网有计算）。
         *    minimumIdle：最小空闲连接（预热）。
         *    connectionTimeout：获取连接超时（池满等待超时抛异常）。
         *    idleTimeout：空闲连接回收时间。
         *    maxLifetime：连接最大存活（定期换新，防数据库断连）。
         *
         * close 归还原理：
         *    连接池用动态代理包装 Connection，close 不真关而是归还池。
         *    所以用 try-with-resources close 连接是归还（高效复用）。
         *
         * Druid（阿里）：
         *    功能全（监控、SQL 防火墙、慢 SQL 统计），国内常见。
         *    性能略逊 HikariCP，监控强。
         *
         * 连接池 vs 裸 DriverManager：
         *    裸：每次建连（贵），适合脚本/测试。
         *    池：复用连接（快），生产必备。
         *
         * 为什么连接池比裸快？
         *    1. 复用连接：避免 TCP+认证开销（建连几十 ms vs 借出微秒）。
         *    2. 预热：池预热连接，首次借出快。
         *    3. 控制并发：池大小限制，防数据库连接数耗尽。
         *
         * ⚠️ 注意：
         *    - 池大小别超数据库 max_connections。
         *    - 连接必须 close（归还），泄漏导致池耗尽。
         *    - 定期监控池使用率（借出/等待/空闲）。
         *
         * 💡 Spring Boot 自动配置 HikariCP：
         *    spring.datasource.url/user/pwd 配置即用。
         *    @Autowired DataSource/MyBatis Mapper 用。
         *    生产监控连接池（Druid 监控页 / Micrometer 指标）。
         *
         * 扩展：连接泄漏检测
         *    HikariCP leakDetectionThreshold：连接借出超时未归还告警。
         *    防止忘记 close 导致池耗尽。
         *
         * 扩展：分库分表连接池
         *    ShardingSphere 管理多数据源连接池。
         *    每个库一个池，路由时选对应池。
         *
         * 扩展：读写分离
         *    主库写，从库读。
         *    多个 DataSource，路由层选主从。
         *    见性能篇 72 课 SQL 优化。
         *
         * 扩展：数据库连接 vs HTTP 连接池
         *    HTTP 也有连接池（HttpClient/OkHttp），原理类似（复用 TCP）。
         *    见 41 课 HTTP。
         *
         * 扩展：Druid 监控
         *    Druid 提供 Web 监控页（SQL 执行统计、慢查询、连接池状态）。
         *    生产排查 SQL 性能问题利器。
         *
         * 扩展：连接池大小调优公式
         *    HikariCP 推荐：connections = ((core_count * 2) + effective_spindle_count)
         *    经验：IO 密集（DB 等待）连接数可多，CPU 密集少。
         *    实际压测调优，监控等待队列。
         */


        // ==================== 练习6：批处理 ====================
        System.out.println("\n========== 练习6 ==========");
        int[] data = {1, 2, 3, 4, 5};
        try {
            int[] result = batchInsert(data);
            System.out.println("批处理结果: " + java.util.Arrays.toString(result));
        } catch (SQLException e) {
            System.out.println("（批处理演示需数据库，逻辑见注释）");
        }

        /*
         * 📚 批处理（addBatch + executeBatch）：
         *
         * try (PreparedStatement ps = conn.prepareStatement("INSERT INTO t(v) VALUES(?)")) {
         *     for (int v : values) {
         *         ps.setInt(1, v);
         *         ps.addBatch();   // 加入批
         *     }
         *     int[] results = ps.executeBatch();   // 一次执行
         * }
         *
         * addBatch：
         *    把当前参数加入批（不执行）。
         *    多次 addBatch 累积。
         *
         * executeBatch：
         *    一次执行批中所有 SQL，返回每条影响行数数组。
         *    一次网络往返发多条 SQL。
         *
         * 批处理比循环单条快多少？
         *    循环单条：N 次 executeUpdate = N 次网络往返 + N 次 SQL 解析。
         *    批处理：1 次 executeBatch = 1 次网络往返 + 批量执行。
         *    1000 条插入：循环可能 10s，批处理 1s 内。快 10 倍+。
         *
         *    数据库支持多值 INSERT（INSERT INTO t VALUES (1),(2),(3)）更快：
         *    ps = conn.prepareStatement("INSERT INTO t VALUES (1),(2),(3)");  // 手拼或动态
         *    或 MyBatis foreach 生成多值 INSERT。
         *
         * 为什么快？
         *    1. 网络往返少：1 次 vs N 次（主要）。
         *    2. SQL 解析少：预编译一次（PreparedStatement）。
         *    3. 事务一次：批在一个事务，一次提交。
         *
         *    addBatch 默认是 Statement 批（多条不同 SQL），PreparedStatement 批是同 SQL 不同参数。
         *    后者更高效（一次预编译）。
         *
         * ⚠️ 注意：
         *    - 大批分片：10万条别一次 addBatch（内存/数据库限制），分批（如每1000条 executeBatch）。
         *    - 事务：批处理在事务内（setAutoCommit(false)）保证原子性。
         *    - 数据库配置：rewriteBatchedStatements=true（MySQL）让批更高效。
         *
         * 💡 大数据导入：
         *    - 数据库原生工具（LOAD DATA INFILE）比 JDBC 批更快。
         *    - 文件导入（CSV → 数据库工具）。
         *    - 分片并行（多线程批处理不同数据段）。
         *
         * 扩展：MyBatis 批处理
         *    <insert id="batchInsert">
         *      INSERT INTO t(v) VALUES
         *      <foreach collection="list" item="item" separator=",">
         *        (#{item})
         *      </foreach>
         *    </insert>
         *    生成多值 INSERT，一次插入多条。
         *
         * 扩展：批处理返回值
         *    executeBatch 返回 int[]，每条影响行数。
         *    SUCCESS_NO_INFO (-2)：执行成功但不知影响行数（数据库不返回）。
         *    实际影响行数可能需 query 确认。
         *
         * 扩展：批处理失败
         *    一条失败：默认继续执行后续（或抛 BatchUpdateException）。
         *    要原子：setAutoCommit(false) + 失败 rollback。
         *    或每条检查返回值。
         *
         * 💡 至此 JDBC 核心讲完：
         *    连接/查询/防注入/事务/连接池/批处理。
         *    生产用 MyBatis/JPA 封装，但理解 JDBC 是排查问题、调优的基础。
         *    下节课 MyBatis 在 JDBC 上封装 SQL 映射。
         *
         * 扩展：JDBC 性能优化总结
         *    1. 连接池（复用连接）
         *    2. PreparedStatement（防注入+预编译缓存）
         *    3. 批处理（批量操作）
         *    4. 合理事务（避免长事务）
         *    5. ResultSet 流式（大结果集）
         *    6. fetchSize 调优（一次取多少行）
         *    7. 索引优化（SQL 层，见性能篇 72 课）
         *    8. 避免 N+1（JOIN/IN 批量查）
         *
         * 扩展：ResultSet 大结果集
         *    默认 ResultSet 一次取所有到内存（OOM 风险）。
         *    setFetchSize(100) 流式（每次取100行），适合大结果。
         *    MySQL 需 TYPE_FORWARD_ONLY + CONCUR_READ_ONLY + fetchSize=Integer.MIN_VALUE 流式。
         *
         * 扩展：JDBC 类型映射
         *    数据库类型 ↔ Java 类型：
         *    VARCHAR ↔ String, INT ↔ int, BIGINT ↔ long, DECIMAL ↔ BigDecimal,
         *    DATE ↔ Date, TIMESTAMP ↔ LocalDateTime, BLOB ↔ byte[]
         *    注意 DECIMAL 用 BigDecimal（精确小数，避免 double 精度）。
         *    日期用 java.time（LocalDateTime），不用过时的 java.sql.Date。
         *
         * 高级特性（少用）：
         *    - 存储过程 CallableStatement
         *    - 触发器、自定义函数
         *    - 元数据 DatabaseMetaData（查表结构等）
         *    生产少直接用，ORM 框架处理。
         *
         * 至此企业篇 JDBC 完成，下节课 MyBatis。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习1 查询 ====================
    static void queryUser(int id) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PWD);
             PreparedStatement ps = conn.prepareStatement("SELECT id, name FROM users WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println("id=" + rs.getInt("id") + " name=" + rs.getString("name"));
                }
            }
        }
    }

    // ==================== 练习2 PreparedStatement 演示 ====================
    static void demoPreparedStatement(String name) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PWD);
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE name = ?")) {
            ps.setString(1, name);   // 参数化，' 被转义，防注入
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) System.out.println(rs.getString("name"));
            }
        }
    }

    // ==================== 练习3 插入 ====================
    static int insertUser(String name, int age) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PWD);
             PreparedStatement ps = conn.prepareStatement("INSERT INTO users(name, age) VALUES(?, ?)")) {
            ps.setString(1, name);
            ps.setInt(2, age);
            return ps.executeUpdate();   // 返回影响行数
        }
    }

    // ==================== 练习4 转账事务 ====================
    static void transfer(int from, int to, double amount) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PWD)) {
            conn.setAutoCommit(false);   // 开启事务
            try {
                try (PreparedStatement ps1 = conn.prepareStatement(
                        "UPDATE account SET balance = balance - ? WHERE id = ?")) {
                    ps1.setDouble(1, amount); ps1.setInt(2, from);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = conn.prepareStatement(
                        "UPDATE account SET balance = balance + ? WHERE id = ?")) {
                    ps2.setDouble(1, amount); ps2.setInt(2, to);
                    ps2.executeUpdate();
                }
                conn.commit();   // 全成功，提交
                System.out.println("转账成功");
            } catch (SQLException e) {
                conn.rollback();   // 失败回滚
                System.out.println("转账失败，已回滚: " + e.getMessage());
            }
        }
    }

    // ==================== 练习6 批处理 ====================
    static int[] batchInsert(int[] values) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PWD);
             PreparedStatement ps = conn.prepareStatement("INSERT INTO t(v) VALUES(?)")) {
            conn.setAutoCommit(false);
            for (int v : values) {
                ps.setInt(1, v);
                ps.addBatch();   // 加入批
            }
            int[] result = ps.executeBatch();   // 一次执行
            conn.commit();
            return result;
        }
    }
}
