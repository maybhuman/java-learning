/**
 * 答案与讲解：继承
 */
class Animal2 {
    protected String name;
    protected int age;
    public Animal2(String name, int age) { this.name = name; this.age = age; }
    public void eat() { System.out.println(name + "在吃东西"); }
    @Override public String toString() { return "Animal2{name='" + name + "', age=" + age + "}"; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Animal2)) return false;
        Animal2 a = (Animal2) o;
        return age == a.age && name.equals(a.name);
    }
}
class Dog2 extends Animal2 {
    private String breed;
    public Dog2(String name, int age, String breed) { super(name, age); this.breed = breed; }
    public void bark() { System.out.println(name + "汪汪叫"); }
    @Override public String toString() { return "Dog2{breed='" + breed + "', " + super.toString() + "}"; }
}
public class Sol07 {
    public static void main(String[] args) {
        Dog2 d = new Dog2("旺财", 3, "哈士奇");
        d.eat();           // 继承自父类
        d.bark();          // 子类自己的方法
        System.out.println(d);
        // 讲解：super(name, age) 调用父类构造方法；@Override重写toString；
        // equals必须重写才能比较内容而非引用
    }
}
