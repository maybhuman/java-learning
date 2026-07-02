/**
 * 答案与详细讲解：集合框架 - Queue
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Sol17 {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1 ====================
        System.out.println("========== 练习1 ==========");
        Queue<Integer> q = new ArrayDeque<>();
        q.offer(1); q.offer(2); q.offer(3);   // 尾入
        System.out.println("peek: " + q.peek());   // 1（看队头不删）
        System.out.println("poll: " + q.poll());   // 1（出队头）
        System.out.println("poll: " + q.poll());   // 2
        System.out.println("size: " + q.size());   // 1

        /*
         * 📚 Queue 操作语义（返回特殊值版）：
         *    offer(e)  入队尾，成功 true（容量受限时可能 false）
         *    poll()   出队头，空时返回 null
         *    peek()   看队头，空时返回 null，不删除
         * 对应抛异常版：add / remove / element
         *
         * 为什么用 ArrayDeque 而非 LinkedList？
         *    ArrayDeque 基于数组，内存连续、缓存友好、无节点指针开销，更快更省。
         *    LinkedList 是链表，每元素多 prev/next 指针，内存碎片化、缓存不友好。
         *    日常队列/栈优先 ArrayDeque。
         */


        // ==================== 练习2 ====================
        System.out.println("\n========== 练习2 ==========");

        // 最小堆（默认）
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();
        minHeap.offer(5); minHeap.offer(2); minHeap.offer(8); minHeap.offer(1); minHeap.offer(9);
        System.out.print("最小堆 poll: ");
        while (!minHeap.isEmpty()) System.out.print(minHeap.poll() + " ");   // 1 2 5 8 9
        System.out.println();

        // 最大堆
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Comparator.reverseOrder());
        maxHeap.offer(5); maxHeap.offer(2); maxHeap.offer(8); maxHeap.offer(1); maxHeap.offer(9);
        System.out.print("最大堆 poll: ");
        while (!maxHeap.isEmpty()) System.out.print(maxHeap.poll() + " ");   // 9 8 5 2 1
        System.out.println();

        // 注意：直接打印不是有序的
        PriorityQueue<Integer> p = new PriorityQueue<>();
        p.offer(5); p.offer(2); p.offer(8); p.offer(1);
        System.out.println("直接打印: " + p);   // 不是 [1,2,5,8]

        /*
         * 📚 PriorityQueue 原理：
         *
         * 1. 底层二叉堆（数组实现的完全二叉树）。
         *    默认最小堆：父节点 ≤ 子节点，根（index0）最小。
         *    offer：加到末尾，"上浮"调整（与父比较交换），O(log n)。
         *    poll：取根，末尾元素补根，"下沉"调整，O(log n)。
         *    peek：看根，O(1)。
         *
         * 2. 为什么直接打印无序？
         *    堆只保证"堆顶（根）最小"，不保证整体有序。
         *    数组存储是层序（BFS），不是排序后的顺序。
         *    要有序输出必须逐个 poll（每次 poll 调整堆，保证下次 poll 的是当前最小）。
         *
         * 3. 最大堆：传 Comparator.reverseOrder()，相当于反转比较，根最大。
         *    自定义对象：传 Comparator.comparingInt(...) 按字段排序。
         *
         * ⚠️ 陷阱：用 for-each 遍历 PriorityQueue 会得到无序结果！
         *    要有序处理必须用 poll 循环（但会清空队列）。
         *    若需"遍历但不删除"，应先复制到 List 排序，或用 TreeSet。
         */


        // ==================== 练习3 ====================
        System.out.println("\n========== 练习3 ==========");

        Deque<Integer> deque = new ArrayDeque<>();

        // 当队列（FIFO）：尾入头出
        deque.offerLast(1); deque.offerLast(2); deque.offerLast(3);
        System.out.println("队列出队: " + deque.pollFirst());   // 1
        System.out.println("队列出队: " + deque.pollFirst());   // 2
        System.out.println("剩余: " + deque);                   // [3]

        // 当栈（LIFO）：头入头出
        deque.clear();
        deque.push(1); deque.push(2); deque.push(3);   // push = addFirst
        System.out.println("栈顶: " + deque.peek());     // 3
        System.out.println("出栈: " + deque.pop());      // 3
        System.out.println("出栈: " + deque.pop());      // 2

        /*
         * 📚 Deque 的双端能力：
         *
         * ArrayDeque 同时实现 Queue 和 Deque，能两种模式切换：
         *    队列：offerLast（尾入）+ pollFirst（头出）→ FIFO
         *    栈：push（头入，=addFirst）+ pop（头出，=removeFirst）→ LIFO
         *
         * push/pop 是栈语义的便捷方法，底层调用 addFirst/removeFirst。
         *
         * 💡 一个 ArrayDeque 既能当队列又能当栈，是 Java 集合的便利之处。
         *    但混用易混淆，建议同一实例只当一种用途。
         *
         * 对比 Stack：
         *    Stack 继承 Vector，方法 synchronized，单线程有同步开销。
         *    ArrayDeque 无同步，更快。栈场景一律用 ArrayDeque。
         */


        // ==================== 练习4 ====================
        System.out.println("\n========== 练习4 ==========");

        int n = 100_000;

        long t1 = System.nanoTime();
        Stack<Integer> stack = new Stack<>();
        for (int i = 0; i < n; i++) stack.push(i);
        for (int i = 0; i < n; i++) stack.pop();
        long t2 = System.nanoTime();
        System.out.println("Stack: " + (t2 - t1) / 1_000_000.0 + " ms");

        long t3 = System.nanoTime();
        ArrayDeque<Integer> ad = new ArrayDeque<>();
        for (int i = 0; i < n; i++) ad.push(i);
        for (int i = 0; i < n; i++) ad.pop();
        long t4 = System.nanoTime();
        System.out.println("ArrayDeque: " + (t4 - t3) / 1_000_000.0 + " ms");

        /*
         * 📚 为什么 ArrayDeque 比 Stack 快？
         *
         * 1. Stack 继承 Vector，所有方法 synchronized：
         *    每次操作获取/释放锁，单线程下也是纯开销（JVM 优化有限）。
         *
         * 2. ArrayDeque 无同步机制，单线程下无锁开销。
         *
         * 3. ArrayDeque 基于数组，内存连续，CPU 缓存命中率高。
         *
         * 💡 Effective Java 建议：栈用 ArrayDeque，不要用 Stack。
         *    Stack 是历史遗留（JDK 1.0），设计有缺陷（继承 Vector 而非组合）。
         *
         * ⚠️ 注意：多线程共享栈才需要同步，此时用 ConcurrentLinkedDeque 或加锁，
         *    而不是用 Stack（Stack 的同步粒度粗，性能仍不如并发包）。
         */


        // ==================== 练习5 ====================
        System.out.println("\n========== 练习5 ==========");

        int[] nums = {3, 2, 1, 5, 6, 4};
        int k = 2;
        int kth = findKthLargest(nums, k);
        System.out.println("第 " + k + " 大: " + kth);   // 5

        /*
         * 📚 Top-K 问题：找第 K 大
         *
         * 思路：维护大小为 K 的最小堆。
         *    遍历数组：
         *      - 堆大小 < K：直接 offer
         *      - 当前元素 > 堆顶：poll 堆顶，offer 当前
         *    遍历完，堆顶即第 K 大（堆里是最大的 K 个，堆顶是其中最小=第 K 大）。
         *
         * 为什么最小堆？
         *    最小堆堆顶最小。我们要"最大的 K 个"中"最小的那个"（第 K 大）。
         *    用最小堆维护候选集，堆顶就是分界点。
         *
         * 复杂度：O(n log K)，比排序 O(n log n) 快（K << n 时）。
         *    空间 O(K)。
         *
         * 对偶问题：找第 K 小 → 用大小为 K 的最大堆（Comparator.reverseOrder）。
         *
         * 💡 这也是面试经典题（LeetCode 215）。
         */


        // ==================== 练习6 ====================
        System.out.println("\n========== 练习6 ==========");

        BlockingQueue<Integer> bq = new LinkedBlockingQueue<>(5);
        AtomicInteger consumed = new AtomicInteger(0);
        int total = 10;

        Thread producer = new Thread(() -> {
            try {
                for (int i = 0; i < total; i++) {
                    bq.put(i);                       // 队满阻塞
                    System.out.println("生产: " + i + " (size=" + bq.size() + ")");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread consumer = new Thread(() -> {
            try {
                while (consumed.get() < total) {
                    Integer item = bq.take();        // 队空阻塞
                    System.out.println("  消费: " + item);
                    consumed.incrementAndGet();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start(); consumer.start();
        producer.join(); consumer.join();
        System.out.println("完成，共消费: " + consumed.get());

        /*
         * 📚 BlockingQueue 生产者-消费者：
         *
         * 1. put：队满时阻塞直到有空间；take：队空时阻塞直到有元素。
         *    无需手写 wait/notify，队列内置阻塞逻辑。
         *
         * 2. 结束判断：消费者消费够 N 个就退出。
         *    用 AtomicInteger 计数（跨线程可见）。
         *    生产者固定生产 N 个。
         *
         * 3. join：等待线程结束，保证主线程最后打印"完成"。
         *
         * 4. InterruptedException 处理规范：
         *    catch 后调 Thread.currentThread().interrupt() 恢复中断标志，
         *    让上层感知（不要吞掉中断）。
         *
         * 💡 这是并发编程经典模式，BlockingQueue 替代了手写 wait/notify，
         *    更简洁更安全（无死锁、无虚假唤醒风险）。
         *
         * ⚠️ 常见错误：
         *    - 消费者用 while(true) 无退出条件 → 永远不结束
         *    - 用 poll() 不阻塞 → 忙等待浪费 CPU
         *    - 不 join → 主线程提前打印完成
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习5：找第 K 大 ====================
    static int findKthLargest(int[] nums, int k) {
        // 最小堆，大小 K
        PriorityQueue<Integer> heap = new PriorityQueue<>(k);
        for (int num : nums) {
            if (heap.size() < k) {
                heap.offer(num);
            } else if (num > heap.peek()) {
                heap.poll();
                heap.offer(num);
            }
        }
        return heap.peek();   // 堆顶 = 第 K 大
    }
}
