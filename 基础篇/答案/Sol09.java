/**
 * 答案与讲解：抽象类与接口
 */
interface Flyable { void fly(); }
interface Swimmable { void swim(); }

// 抽象类：IS-A 关系，有共同属性
abstract class Animal3 {
    protected String name;
    public Animal3(String name) { this.name = name; }
    public abstract void makeSound();
}

// 接口：CAN-DO 关系，一个类可实现多个接口
class Duck extends Animal3 implements Flyable, Swimmable {
    public Duck() { super("鸭子"); }
    @Override public void makeSound() { System.out.println("嘎嘎"); }
    @Override public void fly() { System.out.println("鸭子飞"); }
    @Override public void swim() { System.out.println("鸭子游"); }
}
public class Sol09 {
    public static void main(String[] args) {
        Duck d = new Duck();
        d.makeSound();
        d.fly();
        d.swim();
        // 讲解：抽象类用于"是什么"，接口用于"能做什么"
        // Duck IS-A Animal3, Duck CAN fly and swim
    }
}
