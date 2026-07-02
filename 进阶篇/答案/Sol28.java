/**
 * 答案与详细讲解：原子类
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.*;

public class Sol28 {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：AtomicInteger 基本 ====================
        System.out.println("========== 练习1 ==========");
        AtomicInteger ai = new AtomicInteger(10);
        System.out.println("get: " + ai.get());
        int old1 = ai.getAndIncrement();   // 返回旧值 10，变为 11
        int new1 = ai.incrementAndGet();   // 变为 12，返回新值 12
        int old2 = ai.getAndAdd(5);         // 返回旧值 12，变为 17
        int new2 = ai.addAndGet(5);         // 变为 22，返回新值 22
        System.out.printf("getAndIncrement=%d incrementAndGet=%d getAndAdd=%d addAndGet=%d%n", old1, new1, old2, new2);

        boolean ok = ai.compareAndSet(22, 0);   // 当前22==期望22，设0，成功
        boolean fail = ai.compareAndSet(22, 1); // 当前0≠22，失败
        System.out.println("CAS(22,0): " + ok + ", CAS(22,1): " + fail);

        /*
         * 📚 AtomicInteger 方法：
         * get/set：直接读写（set 仅保证可见性，非 CAS）
         * getAndIncrement：返回旧值，再+1
         * incrementAndGet：+1，返回新值
         * getAndAdd(n)/addAndGet(n)：加减版
         * compareAndSet(expect, update)：CAS，成功返回 true
         *
         * getAndXxx vs XxxAndGet：
         *    getAndXxx 返回操作前的值（旧值）
         *    XxxAndGet 返回操作后的值（新值）
         *    类似 i++（返回旧）vs ++i（返回新）
         *
         * compareAndSet 是 CAS 核心：
         *    "如果当前值==expect，则设为 update，返回 true；否则返回 false"
         *    是构建所有原子操作的基石（incrementAndGet 内部就是 CAS 自旋）。
         */


        // ==================== 练习2：CAS 原子自增 ====================
        System.out.println("\n========== 练习2 ==========");
        AtomicInteger counter = new AtomicInteger(0);
        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 10000; j++) counter.incrementAndGet();
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("最终值: " + counter.get() + " (期望100000)");

        /*
         * 📚 CAS 自旋实现原子自增：
         *
         * incrementAndGet 内部：
         *    do {
         *        old = value;          // 读
         *    } while (!compareAndSet(old, old + 1));  // CAS 失败重试
         *    return old + 1;
         *
         * 无锁也能线程安全：
         *    1. 读当前值 old
         *    2. CAS(old, old+1)：若 value 仍是 old（没被改），设为 old+1，成功
         *    3. 若失败（被其他线程改过），重试（重新读、再 CAS）
         *
         * 相比 synchronized：
         *    - 无锁，不阻塞线程（失败只是重试，不挂起）
         *    - 无上下文切换开销
         *    - 单变量高并发下更快
         *
         * 代价：高竞争下 CAS 失败重试多，CPU 空转（自旋开销）。
         *    极高竞争下可能不如锁（LongAdder 用分段解决，见练习5）。
         *
         * ⚠️ 与 volatile 区别：
         *    volatile int count; count++ 仍非原子（读-改-写三步，volatile 只保证可见性）。
         *    AtomicInteger 用 CAS 保证整个"读改写"原子。
         */


        // ==================== 练习3：AtomicReference 状态机 ====================
        System.out.println("\n========== 练习3 ==========");
        AtomicReference<String> state = new AtomicReference<>("INIT");
        System.out.println("初始: " + state.get());

        // 合法转换
        System.out.println("INIT→RUNNING: " + state.compareAndSet("INIT", "RUNNING"));
        System.out.println("RUNNING→DONE: " + state.compareAndSet("RUNNING", "DONE"));
        System.out.println("当前: " + state.get());

        // 非法转换（跳级）失败
        System.out.println("INIT→DONE(非法): " + state.compareAndSet("INIT", "DONE"));

        /*
         * 📚 AtomicReference：
         *
         * 1. 原子更新对象引用（泛型）。
         * 2. compareAndSet 实现无锁状态转换：
         *    "若当前状态==期望，才转为新状态"，保证转换原子。
         *    多线程同时转换，只有一个成功（CAS），其他失败重试或放弃。
         *
         * 状态机模式：
         *    用 CAS 保证状态流转的原子性 + 合法性（只允许特定转换）。
         *    比加锁更轻量，适合简单状态管理。
         *
         * ⚠️ 注意：
         *    - AtomicReference 保证引用原子，不保证对象内部字段原子。
         *    - 若状态是可变对象（如 List），改对象内部并发仍不安全。
         *    - 状态转换应配合不可变对象（每次转换换新对象）。
         *
         * 💡 典型用途：
         *    - 无锁状态机
         *    - 一次性初始化（CAS null→instance，双重检查锁的变体）
         *    - 无锁数据结构（栈、队列的 head/tail 引用）
         */


        // ==================== 练习4：ABA 问题 ====================
        System.out.println("\n========== 练习4 ==========");
        // ABA 演示：值 A→B→A，CAS 仍成功
        AtomicReference<Integer> ref = new AtomicReference<>(100);
        Thread t1 = new Thread(() -> {
            int old = ref.get();   // 读到 100
            sleep(50);
            // 期间 t2 把 100→200→100
            boolean success = ref.compareAndSet(old, 999);
            System.out.println("[ABA] CAS(100,999) 成功? " + success + "（中间被改过却不知道）");
        });
        Thread t2 = new Thread(() -> {
            sleep(10);
            ref.compareAndSet(100, 200);   // A→B
            sleep(10);
            ref.compareAndSet(200, 100);   // B→A
        });
        t1.start(); t2.start();
        t1.join(); t2.join();

        // 用版本号解决
        AtomicStampedReference<Integer> asr = new AtomicStampedReference<>(100, 0);
        Thread t3 = new Thread(() -> {
            int[] stamp = new int[1];
            int old = asr.get(stamp);   // 读值和版本号
            sleep(50);
            // t4 修改过，版本号变了
            boolean success = asr.compareAndSet(old, 999, stamp[0], stamp[0] + 1);
            System.out.println("[Stamped] CAS 成功? " + success + "（版本号变了，正确失败）");
        });
        Thread t4 = new Thread(() -> {
            sleep(10);
            asr.compareAndSet(100, 200, 0, 1);   // 版本0→1
            sleep(10);
            asr.compareAndSet(200, 100, 1, 2);   // 版本1→2
        });
        t3.start(); t4.start();
        t3.join(); t4.join();

        /*
         * 📚 ABA 问题：
         *
         * 现象：值 A→B→A，CAS 只看值，认为"没变"，CAS 成功。
         *    但实际上中间发生过变化，可能破坏逻辑。
         *
         * 危害场景：
         *    - 无锁栈/队列：弹出 A，压入新 A，CAS 误判栈没变，指针错乱。
         *    - 转账：余额 100→扣款→100，另一线程的 CAS(100,...) 误以为余额没动过。
         *    实际中单纯数值 ABA 多数无害（计数器），但指针/引用复用场景有害。
         *
         * 解决：AtomicStampedReference 加版本号。
         *    CAS 时同时比较值和版本号：(expectedValue, expectedStamp) → (newValue, newStamp)。
         *    每次修改版本号递增，即便值变回原样，版本号不同，CAS 失败。
         *
         * 另一种：AtomicMarkReference（boolean 标记，二态版本）。
         *
         * 💡 实际业务：纯计数/标志 ABA 通常无害，可不处理。
         *    无锁数据结构（栈/队列的节点复用）才需版本号。
         *    普通业务用 AtomicLong 作 ID（单调递增，天然防 ABA）。
         *
         * ⚠️ 本例为演示，真实 ABA 危害需具体场景（如链表节点回收复用）。
         */


        // ==================== 练习5：LongAdder vs AtomicLong ====================
        System.out.println("\n========== 练习5 ==========");
        int n = 1_000_000;
        int nThreads = 10;

        long s1 = System.nanoTime();
        AtomicLong al = new AtomicLong();
        Thread[] ts1 = new Thread[nThreads];
        for (int i = 0; i < nThreads; i++) {
            ts1[i] = new Thread(() -> { for (int j = 0; j < n; j++) al.incrementAndGet(); });
            ts1[i].start();
        }
        for (Thread t : ts1) t.join();
        long d1 = System.nanoTime() - s1;

        long s2 = System.nanoTime();
        LongAdder la = new LongAdder();
        Thread[] ts2 = new Thread[nThreads];
        for (int i = 0; i < nThreads; i++) {
            ts2[i] = new Thread(() -> { for (int j = 0; j < n; j++) la.increment(); });
            ts2[i].start();
        }
        for (Thread t : ts2) t.join();
        long d2 = System.nanoTime() - s2;

        System.out.printf("AtomicLong: %d, 耗时 %.2fms%n", al.get(), d1 / 1e6);
        System.out.printf("LongAdder: %d, 耗时 %.2fms%n", la.sum(), d2 / 1e6);

        /*
         * 📚 LongAdder 为什么快：
         *
         * AtomicLong：所有线程 CAS 同一个 value，高竞争下失败重试多（自旋开销大）。
         *
         * LongAdder：把 value 分散成 base + Cell[]。
         *    - 不同线程优先 CAS 不同的 Cell（按线程 hash 分配）
         *    - 竞争分散到多个 Cell，失败重试少
         *    - sum 时累加 base + 所有 Cell
         *
         * 高并发下吞吐量提升明显（Cell 数随竞争动态扩展）。
         *
         * 代价：
         *    - sum 非强一致瞬时值（累加时 Cell 可能变化）
         *    - 占更多内存（Cell 数组）
         *    - 适合"最终求和"的统计计数，不适合需要精确瞬时值或比较的场景
         *
         * 选择：
         *    - 高并发计数（统计）→ LongAdder（快）
         *    - 低竞争或需精确值/比较 → AtomicLong
         *    - 序列号生成（单调递增、需精确）→ AtomicLong
         *
         * 💡 类似：DoubleAdder/LongAccumulator（自定义累加函数）。
         *
         * ⚠️ 实测耗时受机器影响，LongAdder 在高并发下优势明显，低并发差距小。
         */


        // ==================== 练习6：无锁序列号生成器 ====================
        System.out.println("\n========== 练习6 ==========");
        AtomicInteger idGen = new AtomicInteger(0);
        Set<Integer> ids = ConcurrentHashMap.newKeySet();

        Thread[] ts = new Thread[10];
        for (int i = 0; i < 10; i++) {
            ts[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    int id = idGen.incrementAndGet();   // 原子取 ID
                    ids.add(id);                         // 用并发 Set 收集
                }
            });
            ts[i].start();
        }
        for (Thread t : ts) t.join();
        System.out.println("生成 ID 数: " + ids.size() + " (期望10000，无重复)");

        /*
         * 📚 无锁序列号生成器：
         *
         * AtomicInteger.incrementAndGet 天然适合"生成唯一递增 ID"：
         *    - CAS 保证原子，多线程并发取不重复
         *    - 单调递增（天然防 ABA）
         *
         * 验证：用并发 Set 收集所有 ID，size 应等于总数（无重复）。
         *    若有重复说明非原子（实际不会，AtomicInteger 保证）。
         *
         * 无锁 vs synchronized：
         *    无锁优势：
         *    - 无阻塞，高并发下吞吐高
         *    - 无死锁风险
         *    - 无上下文切换
         *    无锁劣势：
         *    - 高竞争下自旋开销（但序列号生成竞争通常可接受）
         *    - 只适合单变量原子，复合操作仍需锁
         *
         * 💡 分布式唯一 ID 不能用 AtomicInteger（单机），
         *    用 Snowflake（雪花算法）、UUID、数据库自增、Redis INCR。
         *
         * ⚠️ 注意：
         *    - incrementAndGet 是单调递增的，适合 ID（防 ABA）。
         *    - 若 ID 会复用（如连接池 slot 复用），可能 ABA，需版本号。
         *    - 这里 ids 用 ConcurrentHashMap.newKeySet()（并发安全 Set）。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
