/**
 * 答案与详细讲解：并发容器
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Sol27 {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：ConcurrentHashMap 基本 ====================
        System.out.println("========== 练习1 ==========");
        ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();
        map.put("Java", 1); map.put("Python", 2); map.put("C++", 3);
        System.out.println("Java: " + map.get("Java"));
        map.forEach((k, v) -> System.out.println(k + "=" + v));
        // map.put(null, 0);  // ❌ NPE：ConcurrentHashMap 不允许 null

        /*
         * 📚 ConcurrentHashMap：
         * 1. 线程安全的 Map，put/get/forEach 无需 synchronized。
         * 2. 不允许 null key/value（与 HashMap 不同）。
         *    原因：并发下 get 返回 null 无法区分"不存在"还是"值为 null"。
         * 3. 弱一致遍历：迭代器不抛 CME，但不保证反映遍历期间的修改。
         *
         * 原理（JDK 8）：
         *    - 空/无竞争桶：CAS 写入
         *    - 有竞争桶：synchronized 锁桶头节点（粒度=一个桶，非整表）
         *    - 链表 ≥8 转红黑树
         *    并发度从 JDK7 的"段数(16)"提升到"桶数"。
         *
         * ⚠️ 陷阱：误以为 null 可用 → NPE。
         *    误以为 size 精确 → 并发下 size 是估算的（弱一致）。
         */


        // ==================== 练习2：原子复合操作 ====================
        System.out.println("\n========== 练习2 ==========");
        ConcurrentHashMap<String, Integer> counter = new ConcurrentHashMap<>();
        counter.put("count", 0);

        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 10000; j++) {
                    counter.merge("count", 1, Integer::sum);   // 原子：旧值+1
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("最终 count: " + counter.get("count") + " (期望100000)");

        /*
         * 📚 原子复合操作：
         *
         * 错误写法（非原子）：
         *    Integer old = map.get("count");
         *    map.put("count", old + 1);
         *    // get 和 put 之间可能被其他线程插入，丢失更新
         *
         * 原子方法（内部加锁保证原子）：
         *    merge(key, value, remappingFunction)：
         *       key 不存在 → put(key, value)
         *       key 存在 → put(key, f.apply(旧值, value))
         *       计数：merge(k, 1, Integer::sum) 等价于"自增1"，原子。
         *
         *    compute(key, f)：用 f 基于旧值计算新值，原子。
         *    computeIfAbsent/computeIfPresent：存在/不存在时计算。
         *    putIfAbsent(k, v)：不存在才放。
         *
         * 这些方法在 ConcurrentHashMap 内部用 CAS/synchronized 保证原子，
         *    避免了"先 get 再 put"的竞态条件。
         *
         * 💡 并发计数更高效用 AtomicInteger 或 LongAdder（28课），
         *    但 Map 维度的聚合统计用 ConcurrentHashMap + merge 很自然。
         */


        // ==================== 练习3：CopyOnWriteArrayList ====================
        System.out.println("\n========== 练习3 ==========");
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>(new String[]{"A", "B", "C"});

        // 一个线程遍历，另一个线程 add
        Thread reader = new Thread(() -> {
            for (String s : list) {   // 遍历快照，不抛 CME
                System.out.println("读: " + s);
                sleep(20);
            }
        });
        Thread writer = new Thread(() -> {
            sleep(10);
            list.add("D");
            System.out.println("写入 D");
        });
        reader.start(); writer.start();
        reader.join(); writer.join();
        System.out.println("最终: " + list);

        /*
         * 📚 CopyOnWriteArrayList（写时复制）：
         *
         * 读：直接读内部 final 数组，无锁，极快。
         * 写：复制整个数组 → 加元素 → 替换内部引用（加锁保证写互斥）。
         * 遍历：基于快照（遍历开始时的数组引用），遍历期间的写不影响遍历 → 不抛 CME。
         *
         * 适合读多写少：
         *    - 读无锁，性能极佳
         *    - 监听器列表、配置缓存（读多写少）
         *
         * 代价：
         *    - 写复制整个数组 O(n)，频繁写性能差且占内存
         *    - 遍历是快照，不反映遍历期间的修改（弱一致）
         *
         * vs synchronizedList：
         *    synchronizedList 读写都锁，读慢，遍历需手动加锁。
         *    CopyOnWrite 读无锁，读多写少选它。
         *
         * ⚠️ 陷阱：频繁 add/remove 场景误用 → 性能差、内存涨。
         *    读写均衡或写多用 ConcurrentHashMap（如值需 List）或加锁 List。
         *
         * 💡 典型用途：Spring 事件监听器、配置热更新（读多写少）。
         */


        // ==================== 练习4：BlockingQueue 生产者-消费者 ====================
        System.out.println("\n========== 练习4 ==========");
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(5);

        Thread producer = new Thread(() -> {
            try {
                for (int i = 0; i < 10; i++) {
                    queue.put(i);   // 队满阻塞
                    System.out.println("生产: " + i + " (size=" + queue.size() + ")");
                    sleep(10);
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 0; i < 10; i++) {
                    Integer item = queue.take();   // 队空阻塞
                    System.out.println("  消费: " + item);
                    sleep(30);   // 消费慢于生产，会触发阻塞
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });

        producer.start(); consumer.start();
        producer.join(); consumer.join();

        /*
         * 📚 BlockingQueue 生产者-消费者：
         *
         * put：队满阻塞（有空间才放入）。
         * take：队空阻塞（有数据才取出）。
         * 自动协调生产与消费节奏，无需手写 wait/notify。
         *
         * ArrayBlockingQueue(5)：容量5，数组实现，有界。
         *    生产快于消费时，队列满 → put 阻塞，背压生产者。
         *    消费快于生产时，队列空 → take 阻塞，等数据。
         *
         * 方法四套语义：
         *    阻塞：put/take
         *    返回特殊值：offer/poll（满/空返回 false/null）
         *    超时：offer(e,timeout)/poll(timeout)
         *    抛异常：add/remove
         *
         * 线程池就是用 BlockingQueue 作任务队列（26课）。
         *
         * ⚠️ 注意：
         *    - 有界队列防 OOM（生产快于消费时堆积）
         *    - take 响应中断（抛 InterruptedException），要规范处理
         *
         * 💡 这是并发编程最常用模式，比手写 wait/notify 安全简洁。
         */


        // ==================== 练习5：ConcurrentLinkedQueue ====================
        System.out.println("\n========== 练习5 ==========");
        ConcurrentLinkedQueue<Integer> clq = new ConcurrentLinkedQueue<>();
        Thread[] ts = new Thread[5];
        for (int i = 0; i < 5; i++) {
            final int base = i * 1000;
            ts[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) clq.offer(base + j);   // CAS 无锁
            });
            ts[i].start();
        }
        for (Thread t : ts) t.join();
        System.out.println("size: " + clq.size() + " (期望5000)");
        // size 是 O(n) 遍历统计（非精确），并发下可能略不精确

        /*
         * 📚 ConcurrentLinkedQueue：
         *
         * 无锁（CAS）非阻塞队列，Michael-Scott 算法。
         * offer/poll 用 CAS，无锁无阻塞。
         *
         * vs BlockingQueue：
         *    BlockingQueue：阻塞（空时 take 等待），适合生产者-消费者。
         *    ConcurrentLinkedQueue：非阻塞（空时 poll 返回 null），适合高并发无阻塞场景。
         *
         * size 是 O(n)（遍历统计），且并发下不精确——不要用 size 判断队列状态，
         *    用 isEmpty 或 poll 结果。
         *
         * 适用：
         *    - 高并发入队/出队，自己控制节奏（不依赖阻塞）
         *    - 工作窃取、任务分发
         *
         * ⚠️ 陷阱：误用 size 做判断（非精确）。
         *    生产者-消费者用 BlockingQueue 更合适（要阻塞等待）。
         *
         * 💡 选择：
         *    需阻塞（消费者等数据）→ BlockingQueue
         *    纯高并发出入队 → ConcurrentLinkedQueue
         */


        // ==================== 练习6：综合 - 并发词频统计 ====================
        System.out.println("\n========== 练习6 ==========");
        String[] words = "to be or not to be that is the question to be".split(" ");
        ConcurrentHashMap<String, Integer> freq = new ConcurrentHashMap<>();

        int nThreads = 10;
        int chunk = (words.length + nThreads - 1) / nThreads;
        Thread[] ts2 = new Thread[nThreads];
        AtomicInteger idx = new AtomicInteger(0);
        for (int i = 0; i < nThreads; i++) {
            ts2[i] = new Thread(() -> {
                int start, end;
                while (true) {
                    start = idx.getAndAdd(chunk);
                    if (start >= words.length) break;
                    end = Math.min(start + chunk, words.length);
                    for (int k = start; k < end; k++) {
                        freq.merge(words[k], 1, Integer::sum);   // 原子自增
                    }
                }
            });
            ts2[i].start();
        }
        for (Thread t : ts2) t.join();
        freq.forEach((w, c) -> System.out.println("  " + w + ": " + c));

        /*
         * 📚 综合：多线程词频统计
         *
         * 为什么不能直接用 HashMap？
         *    HashMap 非线程安全，多线程 put 可能：
         *    1. 丢失更新（两线程同时写同 key）
         *    2. 结构破坏（并发扩容导致链表成环、数据丢失，甚至死循环 JDK7）
         *    3. size 不一致
         *
         * ConcurrentHashMap + merge：
         *    - merge 原子保证自增正确
         *    - 不同 key 并发（细粒度锁）
         *    - 无需手动加锁
         *
         * 任务分片：
         *    把 words 数组分给多线程处理（chunk 分块）。
         *    用 AtomicInteger 分配起止索引，避免共享索引竞态。
         *
         * Stream 替代（JDK 8+）：
         *    Arrays.stream(words).parallel()
         *          .collect(Collectors.groupingByConcurrent(w -> w, Collectors.counting()));
         *    groupingByConcurrent 是并发版收集器，内部用 ConcurrentHashMap。
         *
         * 💡 这类"分片处理 + 聚合"是并行计算常见模式。
         *    大数据用 ForkJoin 或 Stream parallel，小数据直接串行。
         *
         * ⚠️ 注意：parallel stream 默认用公共 ForkJoinPool，
         *    任务阻塞会拖累其他 parallel 操作。生产用自定义池。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
