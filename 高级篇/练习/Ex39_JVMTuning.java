/**
 * 练习39：JVM调优
 *
 * 难度：★★★★☆
 * 预计用时：55分钟
 *
 * 学习目标：
 * 1. 获取 JVM 参数（Runtime/ManagementFactory）
 * 2. 观察 GC 与内存
 * 3. 理解 JIT 预热
 * 4. 知道排查工具与思路
 *
 * 提示：完成后对比 答案/Sol39.java，查看逐行讲解与多解法
 */

import java.lang.management.*;

public class Ex39_JVMTuning {

    public static void main(String[] args) {

        // ==================== 练习1：JVM 参数 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. Runtime.maxMemory/totalMemory/freeMemory（MB）
        // 2. ManagementFactory.getMemoryMXBean 看堆使用
        // 3. 打印 availableProcessors
        //
        // 思考：maxMemory 由 -Xmx 控制？

        // TODO: 在这里完成



        // ==================== 练习2：GC 观察 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 打印 freeMemory
        // 2. 创建大对象后置 null，System.gc()
        // 3. 打印 freeMemory 变化（观察回收）
        // 4. ManagementFactory.getGarbageCollectorMXBeans 打印 GC 次数

        // TODO: 在这里完成



        // ==================== 练习3：JIT 预热 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 写计算方法 compute()，循环调用 1/1000/100000 次，分别计时
        // 2. 观察首次慢、后续快（JIT 编译热点）
        // 3. 思考：为什么 JMH 要预热？

        // TODO: 在这里完成



        // ==================== 练习4：线程栈分析 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求（写注释）：
        // 1. jstack <pid> 能看到什么？（线程栈、锁、死锁检测）
        // 2. ThreadMXBean 找死锁（findDeadlockedThreads）
        // 3. 思考：CPU 飙高怎么用 jstack 排查？

        // TODO: 在这里完成



        // ==================== 练习5：堆转储思路 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求（写注释）：
        // 1. jmap -dump 生成 .hprof
        // 2. MAT 分析找内存泄漏（支配树、泄漏嫌疑）
        // 3. -XX:+HeapDumpOnOutOfMemoryError 自动转储
        // 4. 思考：什么现象提示内存泄漏？

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 性能排查 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：模拟 CPU 飙高 + 内存增长，写排查步骤
        // 要求（写注释 + 代码模拟）：
        // 1. 模拟：循环创建对象（内存增长）+ 死循环（CPU 飙高）
        // 2. 写排查步骤：top找进程 → top -Hp找线程 → jstack定位 → jmap看堆
        // 3. 思考：如何区分 CPU 问题 vs 内存问题？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol39.java 查看逐行讲解与多解法");
    }
}
