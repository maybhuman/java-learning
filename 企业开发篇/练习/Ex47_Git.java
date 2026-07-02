/**
 * 练习47：Git
 *
 * 难度：★★☆☆☆
 * 预计用时：40分钟
 *
 * 学习目标：
 * 1. 理解三个区与数据流转
 * 2. 掌握基本命令与分支
 * 3. 理解 merge vs rebase 与冲突解决
 *
 * 提示：完成后对比 答案/Sol47.java，查看逐行讲解与多解法
 * 注意：Git 是命令行工具，用注释展示命令 + Java 模拟提交历史
 */

public class Ex47_Git {

    public static void main(String[] args) {

        // ==================== 练习1：三个区 ====================
        System.out.println("========== 练习1 ==========");
        // 要求（写注释图）：
        // 1. 工作区/暂存区/版本库/远程 四个区
        // 2. add/commit/push 的流转
        // 3. 思考：为什么有暂存区？

        // TODO: 在这里完成



        // ==================== 练习2：基本命令 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求（写注释）：
        // 1. init/clone/add/commit/push/pull/fetch
        // 2. status/log/diff 查看状态
        // 3. restore 撤销
        // 4. 思考：pull 和 fetch 区别？

        // TODO: 在这里完成



        // ==================== 练习3：分支 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求（写注释）：
        // 1. branch/checkout(或 switch)/merge
        // 2. main/develop/feature 分支策略
        // 3. 思考：为什么不在 main 直接改？

        // TODO: 在这里完成



        // ==================== 练习4：merge vs rebase ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求（写注释图）：
        // 1. merge 保留分叉历史（合并提交 M）
        // 2. rebase 线性历史（挪到最新后）
        // 3. 黄金法则：别 rebase 已 push 的公共分支
        // 4. 思考：什么时候用 rebase？

        // TODO: 在这里完成



        // ==================== 练习5：冲突解决 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求（写注释 + 冲突标记示例）：
        // 1. 冲突标记 <<<<<<< ======= >>>>>>>
        // 2. 手动编辑解决 + git add + git commit
        // 3. 思考：为什么会冲突？

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 提交历史模拟 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：用 Java 模拟 Git 提交历史（链式 + 分支）
        // 要求：
        // 1. Commit 类（hash/message/parent）
        // 2. 构建一条 main 历史（3个提交）
        // 3. 从 main 第二个提交分出 feature 分支（2个提交）
        // 4. 模拟 merge：feature 合并回 main（合并提交有两个 parent）
        // 5. 打印历史 DAG
        //
        // 思考：Git 怎么用 parent 链记录历史？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol47.java 查看逐行讲解与多解法");
    }
}
