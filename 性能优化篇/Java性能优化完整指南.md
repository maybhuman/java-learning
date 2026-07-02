# Java性能优化完整指南

## 📖 一、代码层面优化

### 1. 字符串优化
```java
// ❌ 不好：频繁拼接
String result = "";
for (int i = 0; i < 10000; i++) {
    result += i;
}

// ✅ 好：使用StringBuilder
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 10000; i++) {
    sb.append(i);
}
String result = sb.toString();
```

### 2. 集合选择
```java
// 随机访问多 → ArrayList
List<String> list = new ArrayList<>();

// 频繁头尾操作 → LinkedList
Deque<String> deque = new LinkedList<>();

// 不重复 + 快速查找 → HashSet
Set<String> set = new HashSet<>();

// 需要排序 → TreeSet
Set<String> sortedSet = new TreeSet<>();

// 键值对 → HashMap
Map<String, Integer> map = new HashMap<>();
```

### 3. 对象创建优化
```java
// ❌ 不好：循环中创建对象
for (int i = 0; i < 1000000; i++) {
    Date date = new Date();
    // 使用date
}

// ✅ 好：重用对象
Date date = new Date();
for (int i = 0; i < 1000000; i++) {
    date.setTime(System.currentTimeMillis());
    // 使用date
}
```

### 4. 异常处理优化
```java
// ❌ 不好：用异常控制流程
try {
    return map.get(key);
} catch (NullPointerException e) {
    return defaultValue;
}

// ✅ 好：用条件判断
return map.containsKey(key) ? map.get(key) : defaultValue;
```

---

## 📖 二、并发优化

### 1. 线程池配置
```java
// CPU密集型
int cpuCount = Runtime.getRuntime().availableProcessors();
int corePoolSize = cpuCount + 1;

// IO密集型
int corePoolSize = cpuCount * 2;

ThreadPoolExecutor executor = new ThreadPoolExecutor(
    corePoolSize,
    corePoolSize * 2,
    60, TimeUnit.SECONDS,
    new LinkedBlockingQueue<>(100),
    new ThreadPoolExecutor.CallerRunsPolicy()
);
```

### 2. 锁优化
```java
// ❌ 不好：锁粒度太大
public synchronized void method() {
    // 100行代码
}

// ✅ 好：缩小锁范围
public void method() {
    // 非同步代码
    synchronized (lock) {
        // 同步代码
    }
    // 非同步代码
}

// ✅ 更好：使用并发容器
ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();

// ✅ 或使用原子类
AtomicInteger count = new AtomicInteger(0);
count.incrementAndGet();
```

### 3. 避免死锁
```java
// ✅ 按顺序获取锁
synchronized (lock1) {
    synchronized (lock2) {
        // 业务逻辑
    }
}

// ✅ 使用tryLock
if (lock1.tryLock()) {
    try {
        if (lock2.tryLock()) {
            try {
                // 业务逻辑
            } finally {
                lock2.unlock();
            }
        }
    } finally {
        lock1.unlock();
    }
}
```

---

## 📖 三、JVM优化

### 1. 堆内存设置
```bash
# 设置初始堆和最大堆相等（避免扩容）
java -Xms4g -Xmx4g -jar app.jar

# 新生代和老年代比例
-XX:NewRatio=2  # 老年代:新生代 = 2:1

# Eden和Survivor比例
-XX:SurvivorRatio=8  # Eden:Survivor = 8:1
```

### 2. GC选择
```bash
# G1 GC（推荐）
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200

# ZGC（低延迟）
-XX:+UseZGC

# 打印GC日志
-Xlog:gc*:file=gc.log:time,level,tags
```

### 3. 元空间设置
```bash
-XX:MetaspaceSize=256m
-XX:MaxMetaspaceSize=512m
```

---

## 📖 四、数据库优化

### 1. 索引优化
```sql
-- 创建索引
CREATE INDEX idx_user_email ON users(email);

-- 复合索引
CREATE INDEX idx_user_name_age ON users(name, age);

-- 查看执行计划
EXPLAIN SELECT * FROM users WHERE email = 'test@example.com';
```

### 2. 慢查询优化
```java
// ❌ 不好：N+1查询
List<User> users = userRepository.findAll();
for (User user : users) {
    List<Order> orders = orderRepository.findByUserId(user.getId());
}

// ✅ 好：批量查询
List<User> users = userRepository.findAll();
List<Long> userIds = users.stream().map(User::getId).collect(Collectors.toList());
List<Order> orders = orderRepository.findByUserIdIn(userIds);
```

### 3. 连接池配置
```java
// HikariCP配置
HikariConfig config = new HikariConfig();
config.setMaximumPoolSize(20);
config.setMinimumIdle(5);
config.setConnectionTimeout(30000);
config.setIdleTimeout(600000);
config.setMaxLifetime(1800000);
```

---

## 📖 五、缓存优化

### 1. 缓存策略
```java
// 旁路缓存
public User getUser(Long id) {
    User user = cache.get(id);
    if (user == null) {
        user = database.get(id);
        if (user != null) {
            cache.put(id, user);
        }
    }
    return user;
}

// 防止缓存穿透
public User getUser(Long id) {
    User user = cache.get(id);
    if (user == null) {
        user = database.get(id);
        if (user != null) {
            cache.put(id, user);
        } else {
            cache.put(id, new NullUser(), 60);  // 缓存空对象
        }
    }
    return user;
}

// 防止缓存击穿（布隆过滤器）
BloomFilter<Long> bloomFilter = BloomFilter.create(Funnels.longFunnel(), 100000);
bloomFilter.put(userId);

if (!bloomFilter.mightContain(userId)) {
    return null;  // 一定不存在
}
```

### 2. 缓存更新
```java
// 先删除缓存，再更新数据库
public void updateUser(User user) {
    cache.delete(user.getId());
    database.update(user);
}

// 延迟双删
public void updateUser(User user) {
    cache.delete(user.getId());
    database.update(user);
    Thread.sleep(1000);
    cache.delete(user.getId());
}
```

---

## 📖 六、性能监控工具

### 1. JVM监控
```bash
# jps：查看Java进程
jps -l

# jstat：查看GC统计
jstat -gc <pid> 1000

# jmap：生成堆转储
jmap -dump:format=b,file=heap.bin <pid>

# jstack：查看线程栈
jstack <pid>
```

### 2. 性能分析
- JProfiler
- VisualVM
- Arthas
- JMH（基准测试）

---

## 💡 优化原则

1. **过早优化是万恶之源** - 先保证正确性
2. **测量后再优化** - 用工具找出瓶颈
3. **20/80原则** - 优化20%的代码解决80%的问题
4. **权衡取舍** - 时间vs空间、简洁vs性能
