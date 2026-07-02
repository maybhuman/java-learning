/**
 * 练习7：继承
 */
class Animal {
    protected String name;
    protected int age;
    public Animal(String name, int age) { this.name = name; this.age = age; }
    public void eat() { System.out.println(name + "在吃东西"); }
    @Override public String toString() { return "Animal{name='" + name + "', age=" + age + "}"; }
}

class Dog extends Animal {
    private String breed;
    public Dog(String name, int age, String breed) {
        super(name, age);
        this.breed = breed;
    }
    public void bark() { System.out.println(name + "汪汪叫"); }
    @Override public String toString() { return "Dog{breed='" + breed + "', " + super.toString() + "}"; }
}

public class Ex07_Inheritance {
    public static void main(String[] args) {
        // TODO 练习1: 创建Dog对象，调用继承的和自己的方法
        // TODO 练习2: 测试super调用父类构造方法
        // TODO 练习3: 重写toString和equals
        // TODO 练习4: 测试Object类方法
        // TODO 练习5: 测试访问控制（private/default/protected/public）
        // TODO 练习6: 实现Employee -> Manager/Developer 继承体系
    }
}
