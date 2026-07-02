/**
 * 练习43：JDBC
 *
 * 难度：★★★☆☆
 * 预计用时：50分钟
 *
 * 学习目标：
 * 1. 掌握 JDBC 核心 API（Connection/PreparedStatement/ResultSet）
 * 2. 理解 PreparedStatement 防注入
 * 3. 掌握事务与批处理
 * 4. 了解连接池
 *
 * 提示：完成后对比 答案/Sol43.java，查看逐行讲解与多解法
 * 注意：真实 JDBC 需数据库驱动+连接，练习用代码模板+注释说明运行方式
 */

import java.sql.*;

public class Ex43_JDBC {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：连接与查询 ====================
        System.out.println("========== 练习1 ==========");
        // 要求（写 JDBC 代码模板）：
        // 1. DriverManager.getConnection(url,user,pwd)
        // 2. prepareStatement("SELECT id,name FROM users WHERE id=?")
        // 3. setInt(1, 100); executeQuery; 遍历 ResultSet
        // 4. try-with-resources 关闭
        //
        // 思考：为什么要 try-with-resources？

        // TODO: 在这里完成



        // ==================== 练习2：防注入对比 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求（写注释 + 代码）：
        // 1. Statement 拼接 "a' OR '1'='1" 演示注入
        // 2. PreparedStatement 参数化防注入
        // 3. 思考：PreparedStatement 为什么能防注入？

        // TODO: 在这里完成



        // ==================== 练习3：增删改 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. INSERT 用 executeUpdate，返回影响行数
        // 2. UPDATE、DELETE 同理
        // 3. 写代码模板
        //
        // 提示：executeUpdate 返回 int

        // TODO: 在这里完成



        // ==================== 练习4：事务（转账） ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. setAutoCommit(false) 开启事务
        // 2. 扣款+加款两个操作
        // 3. 成功 commit，异常 rollback
        // 4. 思考：不回滚会怎样？

        // TODO: 在这里完成



        // ==================== 练习5：连接池 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求（写注释 + 代码模板）：
        // 1. HikariConfig 配置（url/user/pwd/poolSize）
        // 2. HikariDataSource getConnection
        // 3. close 归还连接
        // 4. 思考：连接池为什么比裸 DriverManager 快？

        // TODO: 在这里完成



        // ==================== 练习6：批处理 ====================
        System.out.println("\n========== 练习6 ==========");
        // 要求：
        // 1. 循环 addBatch 加入多条 INSERT
        // 2. executeBatch 一次执行
        // 3. 思考：批处理比循环单条快多少？为什么？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol43.java 查看逐行讲解与多解法");
    }
}
