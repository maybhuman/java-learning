/**
 * 练习30：反射机制
 *
 * 难度：★★★☆☆
 * 预计用时：55分钟
 *
 * 学习目标：
 * 1. 掌握 Class 对象获取（三种方式）
 * 2. 反射创建实例、调用方法、读写字段
 * 3. 理解动态代理
 * 4. 用反射实现简易序列化
 *
 * 提示：完成后对比 答案/Sol30.java，查看逐行讲解与多解法
 */

import java.lang.reflect.*;

public class Ex30_Reflection {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：获取 Class 对象 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 用三种方式获取 String 的 Class：String.class、"".getClass()、Class.forName("java.lang.String")
        // 2. 用 == 判断三者是否同一对象，打印结果
        //
        // 思考：为什么三种方式拿到的是同一对象？

        // TODO: 在这里完成



        // ==================== 练习2：反射创建实例 + 调用方法 ====================
        System.out.println("\n========== 练习2 ==========");
        // 场景：用反射操作 StringBuilder
        // 要求：
        // 1. Class.forName("java.lang.StringBuilder") 获取 Class
        // 2. getDeclaredConstructor().newInstance() 创建实例
        // 3. 反射调用 append(String) 方法追加 "Hello"
        // 4. 反射调用 toString() 打印结果
        //
        // 提示：getMethod("append", String.class)

        // TODO: 在这里完成



        // ==================== 练习3：读写私有字段 ====================
        System.out.println("\n========== 练习3 ==========");
        // 场景：有一个类 User3 { private String name = "init"; }，反射修改 name
        // 要求：
        // 1. 创建 User3 实例
        // 2. getDeclaredField("name")，setAccessible(true)
        // 3. 读取原值，set 新值 "反射修改"，再读打印
        //
        // 思考：setAccessible(true) 的作用与风险？

        // TODO: 在这里完成



        // ==================== 练习4：遍历类的成员 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 获取 String.class 的所有声明方法 getDeclaredMethods()
        // 2. 筛选以 "index" 开头的方法名，打印
        // 3. 打印 String 声明的字段数量 getDeclaredFields()
        //
        // 提示：Arrays.stream(methods).filter(...)

        // TODO: 在这里完成



        // ==================== 练习5：动态代理 ====================
        System.out.println("\n========== 练习5 ==========");
        // 场景：给接口加日志
        // 要求：
        // 1. 接口 GreetService { String greet(String name); }
        // 2. 真实实现打印 "你好,张三"
        // 3. 用 Proxy.newProxyInstance 创建代理，invoke 前后打印日志
        // 4. 调用代理的 greet
        //
        // 提示：Proxy.newProxyInstance(loader, interfaces, handler)

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 简易 JSON 序列化 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：用反射把对象的字段转成 JSON 字符串
        // 要求：
        // 1. 写方法 toJson(Object obj)：遍历 getDeclaredFields，setAccessible，拼成 {"field":value, ...}
        // 2. 定义类 Point { int x; String name; }，实例化后 toJson 序列化
        // 3. 打印 JSON
        //
        // 思考：Jackson 等库怎么用反射做序列化？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol30.java 查看逐行讲解与多解法");
    }
}
