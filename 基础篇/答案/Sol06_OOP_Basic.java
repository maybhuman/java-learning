/**
 * 练习6：面向对象基础 - 答案与讲解
 */

// 学生类
class Student {
    private String name;
    private int age;
    private String studentId;
    private double score;

    public Student() {}

    public Student(String name, int age, String studentId, double score) {
        this.name = name;
        this.age = age;
        this.studentId = studentId;
        this.score = score;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public void setAge(int age) {
        if (age < 0 || age > 150) throw new IllegalArgumentException("年龄非法");
        this.age = age;
    }
    public String getStudentId() { return studentId; }
    public double getScore() { return score; }

    public void introduce() {
        System.out.println("学生：" + name + "，年龄：" + age + "，学号：" + studentId + "，成绩：" + score);
    }

    public boolean isPassed() {
        return score >= 60;
    }

    @Override
    public String toString() {
        return "Student{name='" + name + "', score=" + score + "}";
    }
}

// 银行账户类
class BankAccount {
    private String accountNo;
    private double balance;
    private String holder;

    public BankAccount(String accountNo, String holder, double balance) {
        this.accountNo = accountNo;
        this.holder = holder;
        this.balance = balance;
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("金额必须>0");
        balance += amount;
        System.out.println("存款" + amount + "，余额：" + balance);
    }

    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("金额必须>0");
        if (amount > balance) throw new IllegalStateException("余额不足");
        balance -= amount;
        System.out.println("取款" + amount + "，余额：" + balance);
    }

    public void transfer(BankAccount target, double amount) {
        this.withdraw(amount);
        target.deposit(amount);
        System.out.println("转账成功：" + amount);
    }

    public double getBalance() { return balance; }
}

public class Sol06_OOP_Basic {
    public static void main(String[] args) {
        Student s1 = new Student("张三", 20, "S001", 85);
        Student s2 = new Student("李四", 21, "S002", 55);
        s1.introduce();
        System.out.println(s1.getName() + "及格？" + s1.isPassed());
        System.out.println(s2.getName() + "及格？" + s2.isPassed());

        BankAccount acc1 = new BankAccount("A001", "张三", 1000);
        BankAccount acc2 = new BankAccount("A002", "李四", 500);
        acc1.deposit(200);
        acc1.transfer(acc2, 300);
        System.out.println("acc1余额：" + acc1.getBalance());
        System.out.println("acc2余额：" + acc2.getBalance());
    }
}
