/**
 * 练习44：MyBatis
 *
 * 难度：★★★☆☆
 * 预计用时：50分钟
 *
 * 学习目标：
 * 1. 理解 Mapper 接口 + 映射（XML/注解）
 * 2. 理解 #{} vs ${} 防注入
 * 3. 掌握动态 SQL（if/foreach）
 * 4. 理解结果映射与分页
 *
 * 提示：完成后对比 答案/Sol44.java，查看逐行讲解与多解法
 * 注意：MyBatis 真实运行需框架+数据库，练习用 Java 模拟动态 SQL 拼接 + 注释说明 MyBatis 用法
 */

public class Ex44_MyBatis {

    public static void main(String[] args) {

        // ==================== 练习1：Mapper 接口与映射 ====================
        System.out.println("========== 练习1 ==========");
        // 要求（写注释 + 代码模板）：
        // 1. 定义 UserMapper 接口（selectById/insert）
        // 2. 写对应 XML 映射（namespace+id+#{param}）
        // 3. 注解版 @Select/@Insert
        //
        // 思考：MyBatis 怎么把接口方法映射到 SQL？

        // TODO: 在这里完成



        // ==================== 练习2：#{} vs ${} ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求（写注释）：
        // 1. #{name} 参数化（PreparedStatement ?，防注入）
        // 2. ${name} 拼接（注入风险，仅表名/列名/排序）
        // 3. 思考：为什么排序字段不能用 #{}？

        // TODO: 在这里完成



        // ==================== 练习3：动态 SQL ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求（用 Java 模拟 MyBatis 动态 SQL）：
        // 1. 输入条件对象（name/age 可空）
        // 2. 拼接 WHERE：name 非空加 AND name LIKE ?，age 非空加 AND age=?
        // 3. 处理首个 AND（MyBatis <where> 的智能）
        // 4. 打印拼接的 SQL

        // TODO: 在这里完成



        // ==================== 练习4：结果映射 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求（写注释）：
        // 1. 列名 user_name → 属性 userName，需 resultMap 或别名
        // 2. 写 resultMap 示例
        // 3. 思考：驼峰映射怎么自动开启？

        // TODO: 在这里完成



        // ==================== 练习5：分页 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求（写注释 + 模拟）：
        // 1. PageHelper.startPage(pageNum, pageSize) 后查询自动加 LIMIT
        // 2. 模拟：给 SQL 加 LIMIT offset, size
        // 3. 思考：插件怎么拦截 SQL 加 LIMIT？

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 动态 SQL 拼接器 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：实现简易动态 SQL 构建器（模拟 MyBatis）
        // 要求：
        // 1. 写 SqlBuilder，方法链式：select/from/where/orderBy
        // 2. where 条件动态拼接（非空才加）
        // 3. 模拟 foreach：IN 子句（List → (?,?,...)）
        // 4. 打印最终 SQL + 参数
        //
        // 思考：MyBatis 的动态 SQL 底层怎么实现？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol44.java 查看逐行讲解与多解法");
    }
}
