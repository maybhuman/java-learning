/**
 * 练习34：Optional
 *
 * 难度：★★★☆☆
 * 预计用时：45分钟
 *
 * 学习目标：
 * 1. 掌握创建与安全取值（of/ofNullable/orElse）
 * 2. 掌握链式 map/flatMap/filter
 * 3. 用 Optional 替代层层判空
 *
 * 提示：完成后对比 答案/Sol34.java，查看逐行讲解与多解法
 */

import java.util.Optional;

public class Ex34_Optional {

    public static void main(String[] args) {

        // ==================== 练习1：创建与取值 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. of("hello") / ofNullable(null) / empty() 各创建一个
        // 2. isPresent 判断，orElse 取默认值
        // 3. 思考：of(null) 会怎样？ofNullable(null) 呢？
        //
        // 提示：opt.orElse("默认")

        // TODO: 在这里完成



        // ==================== 练习2：isPresent + ifPresent ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. Optional<String> opt = Optional.ofNullable(可能为null的值)
        // 2. ifPresent 有值才打印
        // 3. isPresent + get 取值（演示不推荐用法）
        //
        // 思考：为什么 get() 不推荐？

        // TODO: 在这里完成



        // ==================== 练习3：map 链式转换 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. Optional<String> 包 "Hello"
        // 2. map(String::toUpperCase) 转大写
        // 3. map(s -> s.length()) 取长度
        // 4. orElse(0) 取值
        //
        // 提示：map 自动包装，链式安全

        // TODO: 在这里完成



        // ==================== 练习4：flatMap 扁平化 ====================
        System.out.println("\n========== 练习4 ==========");
        // 场景：getUserOpt() 返回 Optional<User>，User.getNameOpt() 返回 Optional<String>
        // 要求：
        // 1. 用 flatMap 串联（避免 Optional<Optional<String>>）
        // 2. 思考：用 map 会得到什么类型？
        //
        // 提示：返回 Optional 的方法用 flatMap

        // TODO: 在这里完成



        // ==================== 练习5：filter 过滤 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. Optional<Integer> 包 5
        // 2. filter(n -> n > 3) 过滤，不满足变 empty
        // 3. 再 filter(n -> n > 10) 验证变空
        // 4. orElse(-1) 取值
        //
        // 提示：filter 不满足返回 empty

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 嵌套对象链式访问 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：User → Address → City → name，任一为空都要安全处理
        // 要求：
        // 1. 定义 User/Address/City，getAddressOpt/getCityOpt/getNameOpt 返回 Optional
        // 2. Optional.ofNullable(user).flatMap(...).map(...).orElse("未知城市")
        // 3. 测试 user 为 null、address 为 null 的情况
        //
        // 思考：传统 if 判空 vs Optional 链式，哪个更清晰？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol34.java 查看逐行讲解与多解法");
    }
}
