/**
 * 答案与详细讲解：集合框架 - List
 *
 * 本文件包含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.*;

public class Sol14 {

    public static void main(String[] args) {

        // ==================== 练习1：ArrayList 基本操作 ====================
        System.out.println("========== 练习1 ==========");

        List<String> fruits = new ArrayList<>();
        fruits.add("Apple");
        fruits.add("Banana");
        fruits.add("Cherry");
        fruits.add("Date");
        fruits.add("Elderberry");
        System.out.println("初始: " + fruits);

        fruits.add(2, "Orange");          // 在索引2插入，后续元素后移
        System.out.println("插入Orange后: " + fruits);

        fruits.remove("Banana");          // 按对象删除（equals 匹配第一个）
        System.out.println("删除Banana后: " + fruits);

        fruits.set(0, "Avocado");         // 修改第一个元素
        System.out.println("修改后: " + fruits);

        // 遍历：三种方式
        // 方式1：增强 for（只读遍历，最简洁）
        for (String f : fruits) {
            System.out.print(f + " ");
        }
        System.out.println();
        // 方式2：索引遍历（需要索引时用）
        for (int i = 0; i < fruits.size(); i++) {
            // fruits.get(i)
        }
        // 方式3：迭代器（需删除元素时用，见练习4）

        /*
         * 📚 ArrayList 原理：
         *
         * 1. 内部是 Object[] 数组（实际是 Object[]，泛型擦除）。
         * 2. add：检查容量，不够则扩容（newCapacity = oldCapacity + oldCapacity >> 1，即 1.5 倍）。
         * 3. add(index, e)：数组拷贝移动后续元素，O(n)。
         * 4. get(i)：直接数组下标访问，O(1)。
         * 5. remove(i)：数组拷贝移动，O(n)。
         *
         * 关键：ArrayList 随机访问 O(1)，但中间插入删除 O(n)。
         * 新建 ArrayList 如已知大小，建议 new ArrayList<>(capacity) 避免扩容。
         *
         * ⚠️ remove 陷阱：
         *    list.remove(2)  → 按索引删（int 参数）
         *    list.remove("2")→ 按对象删
         *    list.remove(Integer.valueOf(2)) 若 List<Integer> 想"按对象删2"，必须装箱，
         *    否则 remove(2) 被当作索引删除！
         */


        // ==================== 练习2：LinkedList 队列/栈 ====================
        System.out.println("\n========== 练习2 ==========");

        // 当队列用（FIFO）
        Deque<String> queue = new LinkedList<>();
        queue.offer("A");       // 入队尾（等价 add，满时返回 false 而非抛异常）
        queue.offer("B");
        queue.offer("C");
        System.out.println("队头: " + queue.peek());   // A（查看不移除）
        System.out.println("出队: " + queue.poll());   // A（移除队头）
        System.out.println("剩余: " + queue);          // [B, C]

        // 当栈用（LIFO）
        Deque<String> stack = new LinkedList<>();
        stack.push("X");        // 压栈（等价 addFirst）
        stack.push("Y");
        stack.push("Z");
        System.out.println("栈顶: " + stack.peek());   // Z
        System.out.println("出栈: " + stack.pop());    // Z
        System.out.println("剩余: " + stack);          // [Y, X]

        /*
         * 📚 LinkedList 原理与多态使用：
         *
         * 1. 内部是双向链表（每个节点有 prev/next 指针）。
         * 2. 实现了 List + Deque 接口，既能当列表也能当队列/栈。
         * 3. 头尾操作 O(1)：addFirst/addLast/removeFirst/removeLast/peek/poll/push/pop。
         * 4. 随机访问 O(n)：get(i) 要从头遍历到 i。
         *
         * 💡 接口编程：用 Deque 接收，方便切换实现：
         *    Deque<String> q = new LinkedList<>();   // 也可换 ArrayDeque
         *
         * ⚠️ 性能提示：栈/队列场景优先 ArrayDeque（基于数组，比 LinkedList 快且省内存）。
         *    LinkedList 作为 List 用时，随机访问慢，慎用。
         *
         * offer/poll/peek vs add/remove/get：
         *    前者操作失败返回特殊值（false/null），后者抛异常。
         *    容量受限队列用前者更优雅。
         */


        // ==================== 练习3：性能对比 ====================
        System.out.println("\n========== 练习3 ==========");

        int n = 100_000;
        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();

        // 随机访问对比
        for (int i = 0; i < n; i++) { arrayList.add(i); linkedList.add(i); }

        long t1 = System.nanoTime();
        for (int i = 0; i < 1000; i++) arrayList.get(i);          // O(1)
        long t2 = System.nanoTime();
        for (int i = 0; i < 1000; i++) linkedList.get(i);         // O(n)
        long t3 = System.nanoTime();
        System.out.println("随机访问: ArrayList=" + (t2-t1)/1_000_000.0 + "ms, LinkedList=" + (t3-t2)/1_000_000.0 + "ms");

        // 头部插入对比
        List<Integer> a2 = new ArrayList<>();
        List<Integer> l2 = new LinkedList<>();
        long t4 = System.nanoTime();
        for (int i = 0; i < 10_000; i++) a2.add(0, i);           // O(n) 需移动
        long t5 = System.nanoTime();
        for (int i = 0; i < 10_000; i++) l2.add(0, i);           // O(1)
        long t6 = System.nanoTime();
        System.out.println("头部插入: ArrayList=" + (t5-t4)/1_000_000.0 + "ms, LinkedList=" + (t6-t5)/1_000_000.0 + "ms");

        /*
         * 📚 性能差异根因：
         *
         * ArrayList 随机访问 O(1) vs LinkedList O(n)：
         *    ArrayList 数组下标直接定位；LinkedList 要遍历链表。
         *
         * ArrayList 头部插入 O(n) vs LinkedList O(1)：
         *    ArrayList 需拷贝移动所有元素；LinkedList 只改指针。
         *
         * 💡 选择：
         *    - 随机访问多 → ArrayList（默认首选）
         *    - 头尾增删多 → ArrayDeque / LinkedList
         *    - 几乎所有日常场景 ArrayList 都够好，LinkedList 很少必要
         *
         * ⚠️ 注意：LinkedList 头部插入虽 O(1)，但用 add(index, e) 中间插入仍是 O(n)
         *    （要遍历到 index），别误以为 LinkedList 任意位置插入都快。
         */


        // ==================== 练习4：迭代器安全删除 ====================
        System.out.println("\n========== 练习4 ==========");

        List<Integer> numbers = new ArrayList<>(Arrays.asList(1,2,3,4,5,6,7,8,9,10));

        // ✅ 正确：用迭代器 remove
        Iterator<Integer> it = numbers.iterator();
        while (it.hasNext()) {
            if (it.next() % 2 == 0) {
                it.remove();   // 删除最近 next 返回的元素
            }
        }
        System.out.println("删除偶数后: " + numbers);   // [1,3,5,7,9]

        // JDK 8+ 也可：removeIf（底层也是迭代器）
        List<Integer> numbers2 = new ArrayList<>(Arrays.asList(1,2,3,4,5,6,7,8,9,10));
        numbers2.removeIf(x -> x % 2 == 0);
        System.out.println("removeIf 后: " + numbers2);

        /*
         * 📚 为什么增强 for 里直接 remove 会抛 ConcurrentModificationException？
         *
         * 集合内部维护 modCount（修改次数）。迭代器创建时记录 expectedModCount。
         * 每次迭代 next() 检查 modCount == expectedModCount，不等则抛 CME。
         *
         * 增强 for 底层用迭代器，但直接调用 list.remove() 走的是集合方法，
         * 只改 modCount 不改迭代器的 expectedModCount → 下次 next 检测到不一致 → 抛异常。
         *
         * 迭代器 it.remove() 会同时更新两边，保持一致 → 安全。
         *
         * 💡 现代 Java：优先 removeIf(Predicate)，更简洁，底层即迭代器安全删除。
         *
         * ⚠️ CME 也发生在多线程：一个线程遍历、另一线程修改。
         *    并发场景用 CopyOnWriteArrayList（见进阶篇 27 课）或加锁。
         */


        // ==================== 练习5：排序与搜索 ====================
        System.out.println("\n========== 练习5 ==========");

        List<Integer> nums = new ArrayList<>(Arrays.asList(5, 2, 8, 1, 9, 3));

        Collections.sort(nums);                 // 升序
        System.out.println("升序: " + nums);     // [1,2,3,5,8,9]

        Collections.reverse(nums);
        System.out.println("反转: " + nums);     // [9,8,5,3,2,1]

        Collections.shuffle(nums);
        System.out.println("打乱: " + nums);

        System.out.println("最大: " + Collections.max(nums));
        System.out.println("最小: " + Collections.min(nums));

        Collections.sort(nums);                  // 二分查找前提：必须有序
        int idx = Collections.binarySearch(nums, 5);
        System.out.println("二分查找5: 索引=" + idx);

        /*
         * 📚 Collections 工具方法：
         * 1. sort：基于 TimSort（归并+插入，O(n log n)，稳定）。
         * 2. binarySearch：O(log n)，但要求列表有序且支持随机访问（ArrayList 适合，LinkedList 退化为 O(n)）。
         * 3. max/min：遍历比较，O(n)。
         * 4. JDK 8+ 也可用 Stream：nums.stream().max(...).get()
         *
         * ⚠️ binarySearch 对 LinkedList 仍 O(n)——因为二分需随机访问，链表不支持。
         *    返回值：找到返回索引，找不到返回 -(插入点)-1（负数）。
         */


        // ==================== 练习6：学生管理 ====================
        System.out.println("\n========== 练习6 ==========");

        List<Student> students = new ArrayList<>();
        students.add(new Student(1, "张三", 85));
        students.add(new Student(2, "李四", 92));
        students.add(new Student(3, "王五", 55));
        students.add(new Student(4, "赵六", 78));
        students.add(new Student(5, "钱七", 48));

        // 1. 按分数升序排序
        students.sort(Comparator.comparingInt(Student::getScore));
        System.out.println("按分数升序:");
        students.forEach(s -> System.out.println("  " + s));

        // 2. 分数最高的学生
        Student top = students.stream().max(Comparator.comparingInt(Student::getScore)).orElse(null);
        System.out.println("最高分: " + top);

        // 3. 平均分
        double avg = students.stream().mapToInt(Student::getScore).average().orElse(0);
        System.out.println("平均分: " + String.format("%.2f", avg));

        // 4. 删除不及格（< 60）
        students.removeIf(s -> s.getScore() < 60);
        System.out.println("删除不及格后:");
        students.forEach(s -> System.out.println("  " + s));

        /*
         * 📚 综合要点：
         *
         * 1. 排序：
         *    - 自然排序：元素实现 Comparable<T>，定义自然顺序
         *    - 定制排序：传 Comparator，灵活（升序/降序/多字段）
         *    - Comparator.comparingInt(keyExtractor)：按提取的 key 比较，链式 thenComparing 多字段
         *
         * 2. Stream 处理集合（JDK 8+）：
         *    max/min/average/count/filter/map 链式调用，声明式，可读性好。
         *    返回 Optional，避免 null，用 orElse 处理空情况。
         *
         * 3. removeIf：批量按条件删除，底层迭代器安全。
         *
         * 💡 现代 Java 推荐用 Stream 处理集合计算（聚合/过滤/转换），
         *    传统 for 循环用于有副作用或需要索引的场景。
         *
         * ⚠️ 注意：sort 返回 void（原地排序），Stream 操作返回新集合（不修改原集合）。
         *    students.stream()...sorted()...collect() 不影响 students 本身。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 学生类 ====================
    static class Student {
        int id; String name; int score;
        Student(int id, String name, int score) { this.id = id; this.name = name; this.score = score; }
        int getScore() { return score; }
        @Override
        public String toString() { return name + "(" + score + ")"; }
    }
}
