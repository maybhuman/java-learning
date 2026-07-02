/**
 * 练习6：面向对象基础
 *
 * 难度：★★★☆☆
 * 预计用时：60分钟
 */

class Student {
    // TODO: 定义私有成员变量：姓名、年龄、学号、成绩

    // TODO: 定义构造方法（无参和有参）

    // TODO: 定义 getter/setter 方法

    // TODO: 定义 introduce() 方法，打印学生信息

    // TODO: 定义 isPassed() 方法，判断是否及格（成绩>=60）
}

class BankAccount {
    // TODO: 定义私有成员变量：账号、余额、持有人姓名

    // TODO: 定义构造方法

    // TODO: 定义 deposit(double amount) 存款方法
    //       - 检查金额是否有效（>0）
    //       - 更新余额

    // TODO: 定义 withdraw(double amount) 取款方法
    //       - 检查金额是否有效
    //       - 检查余额是否足够
    //       - 更新余额

    // TODO: 定义 getBalance() 方法，返回余额

    // TODO: 定义 transfer(BankAccount target, double amount) 转账方法
}

class Book {
    // TODO: 定义成员变量：书名、作者、价格、库存数量

    // TODO: 定义构造方法

    // TODO: 定义 borrow() 方法，借书（库存-1）

    // TODO: 定义 returnBook() 方法，还书（库存+1）

    // TODO: 定义 isAvailable() 方法，判断是否有库存
}

public class Ex06_OOP_Basic {

    public static void main(String[] args) {

        // ==================== 练习1：学生类 ====================
        System.out.println("========== 练习1 ==========");

        // TODO: 创建3个学生对象
        // TODO: 打印每个学生的信息
        // TODO: 判断哪些学生及格了


        // ==================== 练习2：银行账户 ====================
        System.out.println("\n========== 练习2 ==========");

        // TODO: 创建2个账户
        // TODO: 存款、取款操作
        // TODO: 测试边界情况（取款超过余额、负数金额等）
        // TODO: 转账操作


        // ==================== 练习3：图书管理 ====================
        System.out.println("\n========== 练习3 ==========");

        // TODO: 创建3本书
        // TODO: 借书、还书操作
        // TODO: 测试库存为0时借书的情况


        // ==================== 练习4：对象数组 ====================
        System.out.println("\n========== 练习4 ==========");

        // TODO: 创建一个学生数组（5个学生）
        // TODO: 计算平均分
        // TODO: 找出分数最高的学生
        // TODO: 按分数排序


        // ==================== 练习5：封装实践 ====================
        System.out.println("\n========== 练习5 ==========");

        // TODO: 设计一个 Person 类
        //       - 年龄必须在 0-150 之间
        //       - 姓名不能为空
        //       - 在 setter 中进行校验


        // ==================== 练习6：综合 - 员工管理系统 ====================
        System.out.println("\n========== 练习6 ==========");

        // TODO: 设计 Employee 类
        //       - 属性：工号、姓名、部门、工资
        //       - 方法：涨工资、降工资、打印信息

        // TODO: 创建员工数组
        // TODO: 计算部门平均工资
        // TODO: 找出工资最高的员工


        System.out.println("\n完成后查看 答案/Sol06_OOP_Basic.java");
    }
}
