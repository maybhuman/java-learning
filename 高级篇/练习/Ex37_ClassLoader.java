/**
 * 练习37：类加载机制
 *
 * 难度：★★★★☆
 * 预计用时：55分钟
 *
 * 学习目标：
 * 1. 掌握三种类加载器与双亲委派
 * 2. 理解 Class.forName vs loadClass
 * 3. 理解类初始化触发条件
 * 4. 能自定义类加载器
 *
 * 提示：完成后对比 答案/Sol37.java，查看逐行讲解与多解法
 */

public class Ex37_ClassLoader {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：获取类加载器 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 打印 String.class.getClassLoader()（应为 null=Bootstrap）
        // 2. 打印 Ex37_ClassLoader.class.getClassLoader()（AppClassLoader）
        // 3. 思考：为什么 String 的类加载器是 null？

        // TODO: 在这里完成



        // ==================== 练习2：双亲委派观察 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 获取 AppClassLoader，打印其 parent（PlatformClassLoader）
        // 2. 打印 PlatformClassLoader 的 parent（Bootstrap=null）
        // 3. 思考：双亲委派的好处？

        // TODO: 在这里完成



        // ==================== 练习3：Class.forName vs loadClass ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 定义类 Init37 { static { System.out.println("初始化"); } }
        // 2. ClassLoader.loadClass("Init37") 不触发初始化（打印前无"初始化"）
        // 3. Class.forName("Init37") 触发初始化（打印"初始化"）
        // 4. Class.forName(name, false, loader) 不初始化
        //
        // 思考：initialize 参数的作用？

        // TODO: 在这里完成



        // ==================== 练习4：初始化触发条件 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求（写注释判断是否触发初始化）：
        // 1. new Init37() 触发？
        // 2. Init37.staticField 触发？
        // 3. Init37.staticFinalConst = 100（常量）触发？
        // 4. Init37[] arr = new Init37[3] 触发？
        // 5. Class.forName 触发？
        // 然后验证（用 static 块打印观察）

        // TODO: 在这里完成



        // ==================== 练习5：自定义类加载器 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. 继承 ClassLoader，重写 findClass 从指定路径读 .class
        // 2. 用自定义加载器加载一个类并实例化
        // 3. 思考：为什么重写 findClass 而非 loadClass？
        //
        // 提示：defineClass(name, bytes, 0, len)

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 同名类隔离 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：两个自定义加载器加载同名类，验证隔离
        // 要求：
        // 1. 写类 Hello37，用两个 MyClassLoader 实例分别加载
        // 2. 打印两个 Class 对象是否相同（应为 false，隔离）
        // 3. 思考：Tomcat 为什么需要这种隔离？
        //
        // 提示：同名类由不同 ClassLoader 加载，是不同 Class 对象

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol37.java 查看逐行讲解与多解法");
    }
}
