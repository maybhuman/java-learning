/**
 * 答案与详细讲解：垃圾回收
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.lang.ref.*;
import java.util.*;

public class Sol36 {

    public static void main(String[] args) {

        // ==================== 练习1：System.gc 观察 ====================
        System.out.println("========== 练习1 ==========");
        Runtime rt = Runtime.getRuntime();
        System.out.println("创建前空闲: " + rt.freeMemory() / 1024 + "KB");
        byte[] big = new byte[10 * 1024 * 1024];   // 10MB
        big = null;                                  // 断开强引用
        System.out.println("置null后空闲: " + rt.freeMemory() / 1024 + "KB");
        System.gc();                                 // 建议 GC
        System.out.println("gc后空闲: " + rt.freeMemory() / 1024 + "KB");

        /*
         * 📚 System.gc()：
         *
         * System.gc() 只是"建议"JVM 进行 GC，不保证立即执行。
         *    JVM 可以忽略（-XX:+DisableExplicitGC 完全禁用）。
         *    实际是否回收、何时回收由 JVM 决定。
         *
         * 为什么不保证：
         *    GC 有成本（STW、CPU），频繁 GC 影响性能。
         *    JVM 根据内存压力自主决定 GC 时机（自适应）。
         *    强制 GC 可能打断 JVM 优化节奏。
         *
         * 置 null 的作用：
         *    big = null 断开强引用，new 的对象不可达（无其他引用）。
         *    下次 GC 时可回收。但回收时机不确定。
         *
         * ⚠️ 生产代码避免 System.gc()：
         *    - 可能导致 Full GC（长停顿）
         *    - 打乱 JVM 自主 GC 策略
         *    框架/库若调 System.gc() 可用 -XX:+DisableExplicitGC 禁用。
         *
         * 💡 本例 freeMemory 可能不立即变化（GC 异步或忽略），
         *    体现了 System.gc 的"建议"特性。
         */


        // ==================== 练习2：软引用 ====================
        System.out.println("\n========== 练习2 ==========");
        SoftReference<byte[]> softRef = new SoftReference<>(new byte[10 * 1024 * 1024]);   // 10MB
        System.out.println("软引用 get: " + (softRef.get() != null ? "有值" : "空"));

        // 尝试撑满内存，触发软引用回收
        List<byte[]> pressure = new ArrayList<>();
        try {
            while (softRef.get() != null) {
                pressure.add(new byte[5 * 1024 * 1024]);   // 每次加5MB
            }
            System.out.println("内存压力后软引用 get: 空（已被回收）");
        } catch (OutOfMemoryError e) {
            System.out.println("OOM 前软引用 get: " + (softRef.get() != null ? "有值" : "空"));
        }

        /*
         * 📚 软引用（SoftReference）：
         *
         * 特性：内存充足时不回收，内存不足时（即将 OOM）才回收。
         *    适合缓存——内存够就留着加速，不够就让 GC 回收避免 OOM。
         *
         * 本例：
         *    SoftReference 持有 10MB 对象。
         *    持续分配内存制造压力 → 内存不足 → JVM 回收软引用指向的对象。
         *    softRef.get() 返回 null（对象被回收）。
         *
         * 应用场景：
         *    - 内存敏感的缓存（图片缓存、页面缓存）
         *    - 可重建的数据（丢了能重新计算/加载）
         *
         * 对比强引用：
         *    强引用持有 → OOM 也不回收。
         *    软引用持有 → 内存不足时回收，避免 OOM。
         *
         * ⚠️ 注意：
         *    - 软引用回收时机不确定（JVM 策略），不保证一定回收后才 OOM。
         *    - 软引用本身也占内存（SoftReference 对象），大量软引用有开销。
         *    - JDK 8+ 软引用回收策略变化（更激进），行为可能与 JDK 7 不同。
         *
         * 💡 现代缓存库（Caffeine/Guava）有更完善的淘汰策略，
         *    比纯软引用更好用，但软引用是基础机制。
         *
         * ⚠️ 本例可能因堆大小不同结果不同：堆大时软引用可能撑满前 OOM（pressure 强引用导致）。
         *    真实软引用回收需 JVM 内存压力足够。
         */


        // ==================== 练习3：弱引用 ====================
        System.out.println("\n========== 练习3 ==========");
        Object obj = new Object();
        WeakReference<Object> weakRef = new WeakReference<>(obj);
        System.out.println("弱引用 get: " + (weakRef.get() != null ? "有值" : "空"));

        obj = null;        // 断开强引用
        System.gc();      // 建议 GC
        System.out.println("断开强引用+GC 后: " + (weakRef.get() != null ? "有值" : "空（已回收）"));

        /*
         * 📚 弱引用（WeakReference）：
         *
         * 特性：只被弱引用引用的对象，下次 GC 就回收（不管内存是否充足）。
         *
         * 对比软引用：
         *    软引用：内存不足才回收（活得久，缓存用）。
         *    弱引用：下次 GC 就回收（活得短，关联映射用）。
         *
         * 本例：
         *    obj 强引用 + weakRef 弱引用 → 对象存活（强引用在）。
         *    obj = null → 只剩弱引用 → 下次 GC 回收 → weakRef.get() = null。
         *
         * 应用场景：
         *    - WeakHashMap：key 弱引用，key 无强引用时条目自动清除。
         *    - 关联对象与对象生命周期绑定（如监听器列表，对象死了监听器自动清）。
         *    - ThreadLocal 的内部实现（ThreadLocalMap key 是弱引用）。
         *
         * 引用强度排序：强 > 软 > 弱 > 虚
         *    强：永不回收（除非断开）
         *    软：内存不足回收
         *    弱：下次 GC 回收
         *    虚：跟踪回收（不影响生命周期，get 总返回 null）
         *
         * ⚠️ 注意：
         *    - System.gc() 是建议，弱引用回收依赖实际 GC 发生。
         *    - 弱引用对象本身（WeakReference 实例）是强引用，要管理其生命周期。
         *    - ReferenceQueue 可配合感知引用被回收（清理资源）。
         *
         * 💡 虚引用（PhantomReference）：
         *    get() 总返回 null，仅用于跟踪对象被回收的时机（配 ReferenceQueue）。
         *    用于资源清理（替代 finalize），但复杂，少用。
         *
         * 扩展：Cleaner（JDK 9+）基于虚引用做资源清理，比 finalize 安全。
         */


        // ==================== 练习4：WeakHashMap ====================
        System.out.println("\n========== 练习4 ==========");
        WeakHashMap<Object, String> whm = new WeakHashMap<>();
        Object key1 = new Object();
        Object key2 = new Object();
        whm.put(key1, "value1");
        whm.put(key2, "value2");
        System.out.println("put 后 size: " + whm.size());   // 2

        key1 = null;      // 断开 key1 强引用
        System.gc();
        System.out.println("key1=null+gc 后 size: " + whm.size());   // 1（key1 条目被清）

        /*
         * 📚 WeakHashMap：
         *
         * WeakHashMap 的 key 是弱引用。
         *    当某个 key 没有外部强引用时，下次 GC 回收 key → 对应条目自动从 Map 移除。
         *
         * 本例：
         *    key1、key2 强引用 + WeakHashMap 弱引用。
         *    key1 = null → key1 对象只剩 WeakHashMap 的弱引用 → GC 回收 → 条目清除。
         *    key2 强引用还在 → 保留。
         *
         * 适合场景：
         *    - 对象 → 附加数据映射，对象生命周期决定映射存在与否。
         *      如：监听器对象 → 注册信息，监听器被回收映射自动清。
         *    - 缓存（弱引用版，比软引用更激进回收）。
         *
         * vs HashMap：
         *    HashMap 强引用 key → 对象不会被回收（即使外部无引用）→ 内存泄漏。
         *    WeakHashMap 弱引用 key → 对象无外部引用时自动清。
         *
         * ⚠️ 注意：
         *    - value 是强引用！若 value 引用 key 会阻止 key 回收（需用弱引用 value 或避免循环）。
         *    - WeakHashMap 非线程安全，多线程用 Collections.synchronizedMap 或并发 Map。
         *    - 清除时机依赖 GC，size 可能滞后。
         *
         * 💡 应用：
         *    - ThreadLocal.ThreadLocalMap 用弱引用 key（防 ThreadLocal 对象泄漏）。
         *    - 监听器注册表（对象回收自动注销）。
         *
         * ⚠️ 但现代缓存多用 Caffeine（软/弱引用 + LRU/LFU + 过期），
         *    WeakHashMap 适合简单关联场景。
         */


        // ==================== 练习5：对象晋升（思考题） ====================
        System.out.println("\n========== 练习5 ==========");
        // 新对象在 Eden 分配。
        // Eden 满 → Minor GC：Eden + 一个 Survivor 存活对象复制到另一 Survivor，原区清空（复制算法）。
        // 存活对象在 Survivor 间来回，每次 GC 年龄+1。
        // 年龄达阈值（默认15，-XX:MaxTenuringThreshold）→ 晋升老年代。
        // 大对象（超过 -XX:PretenureSizeThreshold）直接进老年代（避免新生代复制开销）。
        // Minor GC：新生代 GC，频繁快（存活少）。
        // Full GC：整个堆+方法区，慢，应减少。
        // 观察：-verbose:gc 或 -Xlog:gc*（JDK9+）打印 GC 日志，看晋升和回收。
        System.out.println("（思考题答案见注释，运行无输出）");

        /*
         * 📚 对象晋升机制：
         *
         * 1. 新对象在 Eden 分配（绝大多数）。
         *    大对象（如大数组）可能直接进老年代（-XX:PretenureSizeThreshold），
         *    避免在新生代复制大对象的开销。
         *
         * 2. Eden 满 → Minor GC：
         *    Eden + 当前使用的 Survivor（S0 或 S1）的存活对象复制到另一 Survivor。
         *    原区清空。复制算法（无碎片，适合存活少的新生代）。
         *
         * 3. 对象年龄：
         *    每次 Minor GC 存活，年龄+1。
         *    -XX:MaxTenuringThreshold（默认15）控制晋升年龄。
         *    年龄达标 → 晋升老年代。
         *    动态年龄判断：Survivor 中相同年龄对象总大小 > Survivor 一半，
         *      该年龄及以上对象直接晋升（避免 Survivor 溢出）。
         *
         * 4. Minor GC vs Full GC：
         *    Minor GC：只新生代，频繁、快（存活少，复制开销小）。
         *    Major GC：老年代（常和 Minor 一起叫 Full GC）。
         *    Full GC：整个堆+方法区，慢（标记整理 + 全堆扫描）。
         *    调优目标：减少 Full GC 频率/耗时。
         *
         * 观察命令：
         *    java -verbose:gc -XX:+PrintGCDetails MyApp（JDK 8）
         *    java -Xlog:gc* MyApp（JDK 9+ 统一日志）
         *    jstat -gc <pid> 1s：每秒看堆各代使用。
         *
         * 分代原因：
         *    "朝生夕死"——大多对象很快无用（新生代用复制算法高效回收）。
         *    少数存活久的进老年代（标记整理，避免复制开销）。
         *    分代让不同特征对象用不同算法，整体高效。
         *
         * ⚠️ 陷阱：
         *    - Survivor 太小 → 对象年龄增长快 → 过早晋升老年代 → 老年代膨胀 Full GC。
         *    - 大对象多 → 直接进老年代 → 老年代压力。
         *    - 调 -XX:SurvivorRatio（Eden:Survivor）、-XX:NewRatio（老:新）。
         *
         * 💡 理解晋升有助于诊断 Full GC 频繁问题（看是泄漏还是晋升问题）。
         */


        // ==================== 练习6：缓存对比 ====================
        System.out.println("\n========== 练习6 ==========");

        // 软引用缓存：内存不足时部分被回收，不会 OOM
        List<SoftReference<byte[]>> softCache = new ArrayList<>();
        try {
            for (int i = 0; i < 100; i++) {
                softCache.add(new SoftReference<>(new byte[5 * 1024 * 1024]));   // 5MB
            }
            long alive = softCache.stream().filter(r -> r.get() != null).count();
            System.out.println("软引用缓存: 加入100个5MB，存活 " + alive + " 个");
        } catch (OutOfMemoryError e) {
            System.out.println("软引用缓存 OOM（不应发生，软引用会先被回收）: " + e.getMessage());
        }

        /*
         * 📚 缓存引用选择：
         *
         * 强引用缓存：
         *    List<byte[]> cache，持续 add → 对象永不回收 → OOM。
         *    除非手动清理或限制大小。
         *
         * 软引用缓存：
         *    List<SoftReference> cache，内存不足时自动回收部分 → 避免 OOM。
         *    内存够时全留（加速），不够时让 GC 回收（保命）。
         *
         * 缓存应该用什么引用？
         *    - 缓存可丢失（丢了能重建）→ 软引用（内存敏感）或弱引用（GC 敏感）。
         *    - 缓存必须保留 → 强引用 + 显式淘汰策略（LRU/LFU/大小上限）。
         *    - 推荐用专业缓存库：Caffeine/Guava Cache（软/弱引用 + 淘汰 + 过期 + 统计）。
         *
         * 本例软引用缓存：
         *    100 个 5MB = 500MB，超过堆时软引用被回收部分，存活数 < 100。
         *    （实际存活数取决于堆大小和 GC 时机）
         *    不会 OOM（软引用回收保护）。
         *
         * 对比强引用：
         *    List<byte[]> 同样操作 → 500MB 超堆 → OOM（强引用不回收）。
         *
         * ⚠️ 软引用缓存注意：
         *    - 回收时机不确定，缓存命中率波动。
         *    - 软引用对象本身占内存，过多有开销。
         *    - JDK 8+ 软引用回收更激进（每 MB 堆有一定软引用额度，超了回收）。
         *
         * 💡 生产缓存选型：
         *    - 简单关联 → WeakHashMap
         *    - 单机缓存 → Caffeine（推荐，性能好功能全）
         *    - 分布式缓存 → Redis（见框架生态篇 60 课）
         *
         * 缓存常见问题（见性能优化篇 73 课）：
         *    - 缓存穿透：查不存在的 key，穿透到 DB
         *    - 缓存击穿：热 key 过期，瞬间大量请求打 DB
         *    - 缓存雪崩：大量 key 同时过期
         *    这些用空值缓存、互斥锁、过期时间随机化等解决。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }
}
