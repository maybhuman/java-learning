/**
 * 答案与详细讲解：类加载机制
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.io.*;

public class Sol37 {

    // 练习3/4 带静态块的类
    static class Init37 {
        static {
            System.out.println(">>> Init37 被初始化");
        }
        static int staticField = 100;
        static final int CONST = 999;   // 编译期常量
        int instanceField = 1;
    }

    // 练习5/6 自定义类加载器
    static class MyClassLoader extends ClassLoader {
        private final String classDir;
        private final boolean childFirst;   // true=破坏双亲委派（先自己加载）

        public MyClassLoader(String classDir, boolean childFirst, ClassLoader parent) {
            super(parent);
            this.classDir = classDir;
            this.childFirst = childFirst;
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            // 尝试从 classDir 读 .class 文件加载
            String path = classDir + File.separator + name.replace('.', File.separatorChar) + ".class";
            File f = new File(path);
            if (f.exists()) {
                try {
                    byte[] data = readFile(f);
                    return defineClass(name, data, 0, data.length);
                } catch (IOException e) {
                    throw new ClassNotFoundException(name, e);
                }
            }
            // 找不到，委托父加载器（保持双亲委派 fallback）
            return super.findClass(name);
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (childFirst) {
                // 破坏双亲委派：先自己 find，再委托父
                Class<?> c = findLoadedClass(name);
                if (c == null) {
                    try { c = findClass(name); } catch (ClassNotFoundException e) { }
                    if (c == null) c = super.loadClass(name, false);
                }
                if (resolve) resolveClass(c);
                return c;
            }
            return super.loadClass(name, resolve);   // 默认双亲委派
        }

        private byte[] readFile(File f) throws IOException {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (FileInputStream in = new FileInputStream(f)) {
                byte[] buf = new byte[1024];
                int len;
                while ((len = in.read(buf)) != -1) out.write(buf, 0, len);
            }
            return out.toByteArray();
        }
    }

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：获取类加载器 ====================
        System.out.println("========== 练习1 ==========");
        ClassLoader bootstrap = String.class.getClassLoader();
        ClassLoader app = Sol37.class.getClassLoader();
        System.out.println("String 的加载器: " + bootstrap);   // null
        System.out.println("Sol37 的加载器: " + app);            // AppClassLoader

        /*
         * 📚 三种类加载器：
         *    Bootstrap（C++实现，加载 JDK 核心类如 java.lang.*）
         *    PlatformClassLoader（JDK9+，原 Extension，加载扩展）
         *    AppClassLoader（加载 classpath 用户代码）
         *
         * 为什么 String 的类加载器是 null？
         *    Bootstrap 是 JVM 底层 C++ 实现，不是 Java 对象，getClassLoader() 返回 null。
         *    这不代表"没有加载器"，而是 Bootstrap 不在 Java 层暴露。
         *    用户类由 AppClassLoader 加载，返回非 null。
         *
         * 判断技巧：核心类（java.lang/java.util 等）加载器为 null（Bootstrap）；
         *    用户代码和依赖库为 AppClassLoader。
         *
         * ⚠️ JDK 9 后 Bootstrap 加载 jmods 而非 rt.jar，PlatformClassLoader 替代 ExtClassLoader。
         */


        // ==================== 练习2：双亲委派 ====================
        System.out.println("\n========== 练习2 ==========");
        ClassLoader cl = Sol37.class.getClassLoader();
        while (cl != null) {
            System.out.println(cl);
            cl = cl.getParent();
        }
        System.out.println("null = Bootstrap");

        /*
         * 📚 双亲委派模型：
         *
         * 层级（parent 字段）：
         *    AppClassLoader → parent: PlatformClassLoader → parent: Bootstrap(null)
         *
         * 委派逻辑：loadClass 时先委托 parent，parent 找不到才自己 findClass。
         *    AppClassLoader.loadClass("X")
         *      → 委托 PlatformClassLoader
         *        → 委托 BootstrapClassLoader
         *        ← Bootstrap 找不到（X 非 JDK 核心）
         *      ← Platform 找不到
         *    AppClassLoader 自己 findClass（classpath 找到 X）
         *
         * 双亲委派的好处：
         *    1. 安全：用户写 java.lang.String 不会被加载（Bootstrap 先加载核心 String），
         *       防止核心类被篡改。
         *    2. 唯一性：同一类由同一层级加载，全局唯一，避免重复加载导致类型不一致
         *       （String 由 Bootstrap 加载，全 JVM 同一 Class 对象）。
         *
         * parent 是组合关系（ClassLoader.parent 字段），不是继承。
         *    构造器 super(parent) 或默认用 getSystemClassLoader()（AppClassLoader）作父。
         *
         * ⚠️ 注意：parent.getParent() 到 Bootstrap 返回 null（停止），
         *    循环判断要 cl != null。
         *
         * 💡 双亲委派是 Java 类加载的核心安全机制，理解它才能理解 Tomcat 隔离、JDBC SPI。
         */


        // ==================== 练习3：Class.forName vs loadClass ====================
        System.out.println("\n========== 练习3 ==========");
        ClassLoader loader = Sol37.class.getClassLoader();

        // loadClass 只加载，不初始化（无 static 块输出）
        Class<?> c1 = loader.loadClass("Sol37$Init37");
        System.out.println("loadClass 完成，无'初始化'输出（只加载未初始化）");

        // Class.forName 默认初始化（触发 static 块）
        System.out.println("--- forName 前 ---");
        Class<?> c2 = Class.forName("Sol37$Init37");   // 触发 ">>> Init37 被初始化"
        System.out.println("--- forName 后 ---");

        // Class.forName(name, initialize=false, loader) 不初始化
        // Init37 已初始化，这里用其他类演示（注释说明）
        // Class.forName("X", false, loader) 只加载不初始化

        /*
         * 📚 Class.forName vs ClassLoader.loadClass：
         *
         * loadClass：只执行加载阶段（加载+链接），不执行初始化。
         *    static 块不执行、static 变量不赋值。
         *    用于"只需 Class 对象，不想触发初始化副作用"。
         *
         * Class.forName(name)：
         *    等价 Class.forName(name, true, loader)，加载并初始化。
         *    触发 static 块、static 变量赋值。
         *    JDBC Class.forName("com.mysql.cj.jdbc.Driver") 就是触发 Driver 的 static 块注册。
         *
         * Class.forName(name, initialize, loader)：
         *    initialize=false 只加载不初始化。
         *    按需控制是否触发初始化。
         *
         * initialize 参数作用：
         *    true（默认）：执行类初始化（static 块、static 赋值）。
         *    false：跳过初始化，类已加载但未初始化，首次使用时才初始化。
         *
         * 应用：
         *    - 需要副作用（注册驱动、注册序列化器）→ Class.forName（初始化）。
         *    - 只查类型信息、避免副作用 → loadClass 或 forName(false)。
         *    - 性能：批量预加载类用 loadClass 延迟初始化。
         *
         * ⚠️ 注意：
         *    - 类只初始化一次（已初始化再 forName 不会再触发 static 块）。
         *    - loadClass 已加载的类，forName 直接返回（初始化只一次）。
         *    - 本例第一次 loadClass 不初始化，之后 forName 触发初始化（第一次）。
         *
         * 💡 Spring 懒加载、插件机制常用 Class.forName(false) 预加载不初始化。
         */


        // ==================== 练习4：初始化触发条件 ====================
        System.out.println("\n========== 练习4 ==========");
        System.out.println("(Init37 已初始化，下面注释说明触发条件)");

        /*
         * 📚 类初始化触发条件（执行 <clinit> = static 块 + static 赋值）：
         *
         * 触发初始化（主动使用）：
         * 1. new 实例：new Init37() ✅
         * 2. 访问/修改 static 字段（非 final 常量）：Init37.staticField ✅
         * 3. 调用 static 方法 ✅
         * 4. 反射：Class.forName ✅
         * 5. 初始化子类时，父类先初始化 ✅
         * 6. main 类首次启动 ✅
         *
         * 不触发初始化（被动使用）：
         * 1. 引用 static final 常量（编译期常量，ConstantValue）：
         *    Init37.CONST → 直接用常量值，不初始化（常量在准备阶段已赋值，存调用方常量池）
         * 2. 通过数组定义类：Init37[] arr = new Init37[3] → 不初始化 Init37
         * 3. ClassLoader.loadClass：只加载不初始化
         * 4. 调用父类的 static 字段，子类不初始化（只有父类初始化）
         *
         * 验证方法：在 static 块打印，观察哪些操作触发打印。
         *
         * 为什么 final 常量不触发初始化？
         *    static final 基本类型/String 常量（编译期可确定值）在 class 文件有 ConstantValue 属性，
         *    准备阶段就赋值（非默认值），不需要初始化。
         *    编译时常量值被内联到调用方字节码，不访问定义类，所以不初始化。
         *
         *    非 final 的 static 字段或非编译期常量（如 static final X = new Object()）仍需初始化。
         *
         * ⚠️ 注意：
         *    - 数组创建 Init37[3] 不初始化 Init37（数组类型是另一类，由 JVM 自动生成）。
         *    - 子类初始化触发父类初始化，但父类初始化不触发子类。
         *
         * 💡 理解初始化触发避免意外副作用：
         *    - 加载类查信息用 loadClass（不初始化）。
         *    - 需要注册逻辑用 forName（初始化触发 static 块注册）。
         *
         * 扩展：类卸载
         *    ClassLoader 被回收时，它加载的类才卸载。Bootstrap 加载的核心类永不卸载。
         *    自定义 ClassLoader 不回收 → 类不卸载 → 元空间泄漏（见 35 课）。
         */


        // ==================== 练习5：自定义类加载器 ====================
        System.out.println("\n========== 练习5 ==========");
        // 演示：自定义加载器结构（从 classDir 加载，找不到则委托父）
        String tempDir = System.getProperty("java.io.tmpdir");
        MyClassLoader myLoader = new MyClassLoader(tempDir, false, Sol37.class.getClassLoader());
        // 用自定义加载器加载已有类（会委托到 AppClassLoader，演示委派）
        Class<?> loaded = myLoader.loadClass("java.lang.String");
        System.out.println("自定义加载器加载 String: " + loaded.getName() + ", loader=" + loaded.getClassLoader());

        /*
         * 📚 自定义类加载器：
         *
         * 实现：
         *    1. 继承 ClassLoader
         *    2. 重写 findClass（不要重写 loadClass，保持双亲委派）
         *    3. findClass 中：自定义方式获取字节码（文件/网络/解密），defineClass 定义类
         *
         * defineClass(name, bytes, offset, len)：
         *    把字节数组转成 Class 对象（JVM 底层实现，C++）。
         *    这是"定义类"的核心 API。
         *
         * 为什么重写 findClass 不重写 loadClass？
         *    loadClass 实现了双亲委派（先委托 parent）。
         *    重写 loadClass 会破坏委派（除非明确要隔离，如 Tomcat）。
         *    重写 findClass：parent 加载不了时才调 findClass，保持委派。
         *    这是推荐做法——保留安全机制，只定制"如何找字节码"。
         *
         * 本例 MyClassLoader：
         *    - childFirst=false：标准双亲委派（loadClass 委派 parent，找不到才 findClass）。
         *    - findClass 先从 classDir 找 .class，找不到 super.findClass（委托父）。
         *
         * 用途：
         *    - 从网络/加密文件加载类（解密后 defineClass）
         *    - 热部署：监控 class 变化，用新 ClassLoader 重新加载
         *    - 类隔离：Tomcat 每 webapp 独立 ClassLoader
         *
         * ⚠️ 注意：
         *    - 同一字节码由不同 ClassLoader 加载 = 不同 Class 对象（见练习6）。
         *    - 自定义加载器需正确设置 parent（super(parent)），否则 parent 为 AppClassLoader。
         *    - ClassLoader 不回收 → 类不卸载，注意生命周期（热部署要释放旧加载器）。
         *
         * 💡 热部署原理：
         *    类已加载不能重新加载（同一 ClassLoader 的 findLoadedClass 缓存）。
         *    热部署：创建新 ClassLoader 加载新版本类，旧 ClassLoader 释放（GC 卸载旧类）。
         *    JRebel/spring-boot-devtools 用类似机制。
         *
         * 扩展：JDK 9 模块系统，加载器与 ModuleLayer 配合，更复杂但更安全。
         */


        // ==================== 练习6：同名类隔离 ====================
        System.out.println("\n========== 练习6 ==========");
        System.out.println("同名类隔离原理（见注释）");

        /*
         * 📚 同名类隔离：
         *
         * 判断两个 Class 是否"相同"的依据：
         *    不仅看类全限定名，还要看 ClassLoader！
         *    同名 + 同 ClassLoader = 同一 Class（同一类型）。
         *    同名 + 不同 ClassLoader = 不同 Class（不同类型，instanceof 互不相认）。
         *
         * 隔离演示（原理）：
         *    MyClassLoader loaderA = new MyClassLoader(dirA, true, null);  // 破坏委派，无父
         *    MyClassLoader loaderB = new MyClassLoader(dirB, true, null);
         *    Class<?> classA = loaderA.loadClass("Hello");   // 从 dirA 加载 Hello.class
         *    Class<?> classB = loaderB.loadClass("Hello");   // 从 dirB 加载 Hello.class
         *    System.out.println(classA == classB);   // false！不同加载器=不同类型
         *    Object a = classA.newInstance();
         *    System.out.println(a instanceof classB);   // false（不是同一类型）
         *
         * 为什么 childFirst=true（破坏委派）？
         *    若保持双亲委派，两个加载器都委托到同一 parent（AppClassLoader），
         *    parent 加载 Hello 一次，两个加载器返回同一 Class（不隔离）。
         *    破坏委派（先自己 findClass），各自 defineClass，得到不同 Class。
         *
         * Tomcat 为什么需要隔离？
         *    同一 Tomcat 部署多个 webapp，可能依赖不同版本的同一库（如 webappA 用 lib v1，webappB 用 v2）。
         *    若共享 ClassLoader，后加载的覆盖先加载的，版本冲突。
         *    每 webapp 独立 WebappClassLoader（破坏委派，先自己加载），各自加载自己的库版本，
         *    互不影响——这是"类隔离"。
         *
         * 类隔离的代价：
         *    - 内存：同一份类被多次加载（每加载器一份）。
         *    - 类型转换：A 加载器加载的 X 不能强转成 B 加载器的 X（不同类型）。
         *    - 沟通需用父加载器共享的类（如 Object，Bootstrap 加载，全局唯一）。
         *
         * 验证身份更完整：ClassLoader + 类名。
         *    反射时 Class.forName(name, true, loader) 需指定加载器。
         *
         * ⚠️ 注意：
         *    - 本练习未实际加载（需要磁盘 .class 文件），用注释讲清原理。
         *    - 真实隔离需准备两份不同 .class + 破坏委派的加载器。
         *    - OSGi/Java9 模块化是更系统化的隔离方案。
         *
         * 💡 理解"类身份 = 类名 + ClassLoader"是看懂 Tomcat/Spring 隔离、热部署的关键。
         *    这也是为什么反射、序列化要注意 ClassLoader 一致性。
         *
         * 扩展：线程上下文类加载器（TCCL）
         *    Thread.currentThread().getContextClassLoader()。
         *    解决"父加载器需要加载子加载器才能加载的类"（如 JDBC SPI：
         *    DriverManager 在 Bootstrap，需加载 classpath 的 MySQL Driver）。
         *    TCCL 让父加载器借用线程的类加载器（通常是 AppClassLoader）加载应用类。
         *    这是双亲委派"被破坏"的经典场景，见设计模式/框架篇。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }
}
