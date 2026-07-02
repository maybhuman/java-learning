/**
 * 答案与详细讲解：正则表达式
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.regex.*;

public class Sol42 {

    public static void main(String[] args) {

        // ==================== 练习1：数字匹配 ====================
        System.out.println("========== 练习1 ==========");
        // 预编译 Pattern（复用，性能）
        Pattern numPattern = Pattern.compile("\\d+");
        Matcher m = numPattern.matcher("abc123def456ghi789");
        while (m.find()) {
            System.out.println("数字: " + m.group() + " 位置[" + m.start() + "," + m.end() + "]");
        }

        /*
         * 📚 find 与 matches：
         *
         * find()：在串中查找下一个匹配的子串，找到返回 true，可重复调用遍历所有。
         *    每次找到后 group() 返回匹配内容，start()/end() 返回位置。
         *
         * matches()：整个串是否完全匹配模式（从头到尾）。
         *    "abc123".matches("\\d+") → false（整体不是纯数字）。
         *
         * 区别：
         *    matches：整体匹配（像 equals）。
         *    find：查找子串（像 contains）。
         *
         * Pattern 预编译：
         *    Pattern.compile("\\d+") 编译一次，matcher 多次复用。
         *    比 str.matches("\\d+")（每次编译）快。
         *    循环/高频场景务必预编译（static final Pattern）。
         *
         * 双重转义：
         *    正则 \d 在 Java 字符串里写 "\\d"（\ 是字符串转义符，要先转义自身）。
         *    \w → "\\w"，\. → "\\."。
         *    这是 Java 正则最易错点，忘加导致编译错误或匹配失败。
         *
         * ⚠️ 常见错误：
         *    - 写 "\d"（单斜杠）→ 编译错误（\d 不是合法转义）。
         *    - 循环里 matches 不预编译 → 性能差。
         *    - find 后忘 group 取值。
         *
         * 💡 group() / group(0) 是整体匹配，group(1)/group(2) 是捕获组（见练习3/6）。
         *
         * 扩展：String 的正则方法
         *    "abc123".matches("\\w+") → true（整体）
         *    "a,b,c".split(",") → [a,b,c]
         *    "123".replaceAll("\\d", "*") → "***"
         *    内部都用 Pattern/Matcher，简单场景够用。
         */


        // ==================== 练习2：手机号验证 ====================
        System.out.println("\n========== 练习2 ==========");
        // ^1[3-9]\d{9}$ 中国手机号：1开头，第二位3-9，后9位数字
        Pattern phonePattern = Pattern.compile("^1[3-9]\\d{9}$");
        String[] phones = {"13812345678", "12345678901", "1381234567", "23812345678"};
        for (String p : phones) {
            System.out.println(p + " 合法? " + phonePattern.matcher(p).matches());
        }

        /*
         * 📚 手机号正则 ^1[3-9]\d{9}$：
         *
         * 分解：
         *    ^       字符串开头
         *    1       第1位是1
         *    [3-9]   第2位是3-9（中国手机号第二位范围）
         *    \d{9}   后9位数字（共11位）
         *    $       字符串结尾
         *
         * 为什么用 ^ $？
         *    matches 默认整体匹配，^ $ 其实可省（matches 要求整体）。
         *    但用 ^ $ 语义清晰，且 find/replaceAll 时 ^ $ 关键（控制位置）。
         *    matches 整体匹配时 ^ $ 冗余但无害。
         *
         * 字符类 [3-9]：
         *    匹配 3-9 任一字符（范围）。
         *    [abc] 匹配 a/b/c，[^abc] 匹配非 a/b/c，[a-z] 匹配 a-z。
         *
         * 量词 {9}：
         *    \d{9} 恰好9位数字。
         *    {3,5} 3到5次，{3,} 至少3次，* 0或多次，+ 1或多次，? 0或1次。
         *
         * 测试用例设计：
         *    - 合法：13812345678（11位，1开头，第二位3-9）
         *    - 非法：12345678901（第二位2，不在3-9）
         *    - 非法：1381234567（10位，少一位）
         *    - 非法：23812345678（首位2，不是1）
         *    边界测试是正则验证的关键。
         *
         * ⚠️ 注意：
         *    - 正则只能校验格式，不能校验号码是否真实存在/已分配。
         *    - 运营商号段变化，[3-9] 可能需更新（如虚拟运营商 170/171）。
         *    - 严格校验结合业务（查运营商号段库）。
         *
         * 💡 实战正则维护：手机/身份证正则随规则变化，集中常量管理。
         *
         * 扩展：身份证正则
         *    ^\d{17}[\dXx]$  18位（前17数字，最后数字或X）
         *    严格校验含地区码、生日、校验位算法。
         *
         * 邮箱正则（RFC 5322 复杂，常用简化版）：
         *    ^[\w.-]+@[\w.-]+\.[a-zA-Z]{2,}$
         *    严格校验邮箱很复杂（RFC），实际用简化版 + 发送验证邮件确认。
         *
         * 扩展：正则可视化
         *    regex101.com / debuggex.com 在线测试+解释，开发利器。
         *
         * 双重转义：\\d 在字符串里是 \d（正则）。
         *    ^ $ \\d{9} 在字符串里是 ^ $\d{9}（正则）。
         *
         * Java 的 \\ 在字符串里是一个 \，正则看到 \d。
         *    这是 Java 正则的"双重转义"特性，初学易错。
         */


        // ==================== 练习3：邮箱提取 ====================
        System.out.println("\n========== 练习3 ==========");
        String text = "联系 alice@test.com 或 bob@example.org 也可 cc@site.cn";
        Pattern emailPattern = Pattern.compile("[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}");
        Matcher em = emailPattern.matcher(text);
        while (em.find()) {
            System.out.println("邮箱: " + em.group());
        }

        /*
         * 📚 邮箱提取（find 子串）：
         *
         * 正则 [\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}：
         *    [\\w.-]+   用户名（字母数字下划线、点、减号）
         *    @          @
         *    [\\w.-]+   域名
         *    \\.        点（. 在正则是任意字符，匹配字面点要转义 \\.）
         *    [a-zA-Z]{2,}  顶级域名（字母，至少2位）
         *
         * find 提取所有：
         *    while(m.find()) m.group() 遍历串中所有匹配子串。
         *    不要求整体匹配（不像 matches）。
         *
         * . 的转义：
         *    正则 . 是"任意字符"（默认不含换行）。
         *    匹配字面点要 \\.（在字符串 \\，正则 \.）。
         *    忘转义：a@test.com 的 . 会匹配任意字符（如 a@testAcom 也匹配）。
         *
         * 邮箱正则的严谨度：
         *    本例是简化版，会误匹配一些非法邮箱（如 a@b.c.d 算合法）。
         *    严格 RFC 5322 正则极长，实际用简化版 + 验证邮件确认。
         *
         * 分组提取（更复杂场景）：
         *    Pattern.compile("([\\w.-]+)@([\\w.-]+)\\.(\\w+)")
         *    m.group(1) 用户名，group(2) 域名，group(3) 顶级域名。
         *    需要拆分各部分时用捕获组。
         *
         * ⚠️ 注意：
         *    - 正则提取基于文本模式，不能验证邮箱真实性。
         *    - 复杂文本（如含邮箱的 HTML）需先去标签或更精细正则。
         *    - find 不重叠：下次 find 从上次匹配后开始。
         *
         * 💡 实战：表单邮箱校验用简化正则 + 发验证码邮件，双保险。
         *
         * 扩展：非捕获组 (?:...)
         *    不需要提取的组用 (?:...) 避免存储，性能略好。
         *    (\\w+)@(\\w+) vs (?:\\w+)@(?:\\w+) 后者不捕获。
         *
         * 零宽断言（预查）：
         *    (?<=key=value)value → 提取 key= 后的 value。
         *    (?<=ISBN: )\\d+ → ISBN: 后的数字。
         *    零宽断言匹配位置不消费字符，用于"某模式之后/之前"。
         *
         * 分组命名（命名捕获组，JDK 7+）：
         *    Pattern.compile("(?<year>\\d{4})-(?<month>\\d{2})")
         *    m.group("year") / group("month") 按名取，比 group(1) 可读。
         *
         * 扩展：Pattern 命名组提升复杂正则可读性。
         */


        // ==================== 练习4：脱敏替换 ====================
        System.out.println("\n========== 练习4 ==========");
        String content = "电话13812345678和13987654321请回拨";
        // 分组：(1xx)(4位)(4位) → 保留前3+后4，中间4位变****
        String masked = content.replaceAll("(1\\d{2})(\\d{4})(\\d{4})", "$1****$3");
        System.out.println("脱敏后: " + masked);

        /*
         * 📚 替换与分组引用：
         *
         * replaceAll(regex, replacement)：
         *    把所有匹配 regex 的子串替换为 replacement。
         *    replacement 中 $1 $2 引用捕获组。
         *
         * 脱敏正则 (1\\d{2})(\\d{4})(\\d{4})：
         *    (1\d{2})   捕获组1：1开头3位
         *    (\d{4})    捕获组2：中间4位（要脱敏）
         *    (\d{4})    捕获组3：后4位
         *    替换为 $1****$3（组1 + **** + 组3），组2被替换掉。
         *
         * $1 $2 引用：
         *    replacement 里 $1 表示第1个捕获组内容，$2 第2个。
         *    "$1****$3" → 组1 + 字面 **** + 组3。
         *    巧妙用于脱敏（保留前后，中间脱敏）。
         *
         * 贪婪 .* 在替换中的影响：
         *    若用 .*（贪婪）匹配范围，会过度匹配。
         *    如 "13812345678和13987654321".replaceAll("1.*8", "X")
         *    贪婪 .* 从第一个1到最后一个8，整个匹配，替换成 X（过度）。
         *    用 .*?（非贪婪）会匹配最短，可能多个小匹配。
         *    本例用具体 \\d{4}（定长）避免贪婪问题。
         *
         * 贪婪 vs 非贪婪：
         *    贪婪（默认 * +）：尽可能多匹配。
         *       "<a><b>".replaceAll("<.*>", "") → ""（整串匹配替换）
         *    非贪婪（*? +?）：尽可能少匹配。
         *       "<a><b>".replaceAll("<.*?>", "") → ""（两个标签分别匹配替换）
         *    提取/替换特定范围用非贪婪。
         *
         * ⚠️ 常见错误：
         *    - 贪婪 .* 导致替换范围过大（要非贪婪或定长）。
         *    - $ 后跟数字歧义：$10 是组1后接0 还是组10？用 ${1}0 明确。
         *    - replacement 里 $ 需转义（\\$）。
         *
         * 💡 脱敏应用：日志/展示中隐藏敏感信息（手机、身份证、卡号）。
         *    保留部分便于识别，中间脱敏。
         *
         * 扩展：replaceFirst 只替换第一个匹配。
         *    replaceAll 替换所有。
         *
         * 替换回调（复杂替换）：
         *    Matcher.appendReplacement + appendTail 可定制替换逻辑。
         *    如根据匹配内容动态决定替换值。
         *    Pattern.compile("\\d+").matcher(s) → while find → appendReplacement(sb, transform(group))。
         *
         * 扩展：函数式替换（JDK 9+）
         *    Matcher.replaceAll(match -> match.group().toUpperCase())
         *    用函数处理每个匹配，灵活。
         */


        // ==================== 练习5：多分隔符分割 ====================
        System.out.println("\n========== 练习5 ==========");
        String raw = "a, b;;c,, d";
        String[] parts = raw.split("[,\\s;]+");
        System.out.println("分割结果:");
        for (String p : parts) System.out.println("  [" + p + "]");
        // 注意：开头是分隔符时，第一个元素是空串
        System.out.println("元素数: " + parts.length);

        /*
         * 📚 split 多分隔符分割：
         *
         * split("[,\\s;]+")：
         *    [,\\s;]  字符类：逗号、空白、分号任一
         *    +        量词：一个或多个（连续分隔符合并）
         *
         * + 量词的作用：
         *    连续多个分隔符合并成一次分割。
         *    不用 +（[,\\s;]）：a,b;;c → ["a","b","","c"]（;; 产生空串）。
         *    用 +（[,\\s;]+）：a,b;;c → ["a","b","c"]（;; 合并）。
         *    多数分割场景用 + 避免空串。
         *
         * 字符类 [,\\s;]：
         *    匹配方括号内任一字符。
         *    \\s 是空白（空格/tab/换行），在字符类内也有效。
         *    注意字符类内 . 是字面点（不需转义），但 \\ 仍需双重转义。
         *
         * split 陷阱：
         *    1. 开头是分隔符 → 第一个元素空串。
         *       ",a,b".split(",") → ["","a","b"]。
         *    2. 结尾分隔符默认被去除（limit=0），加 limit=-1 保留。
         *       "a,b,".split(",") → ["a","b"]（末尾空串去除）。
         *       "a,b,".split(",",-1) → ["a","b",""]（保留）。
         *    3. 空串分割 → [""]（不是空数组）。
         *
         * limit 参数：
         *    split(regex, n) 最多分 n 段。
         *    n=0 去除尾部空串（默认）。
         *    n<0 保留所有（含尾部空串）。
         *    n>0 最多 n 段，剩余不分。
         *
         * ⚠️ 注意：
         *    - split 基于正则，特殊字符（. | $ 等）要转义。
         *      "a.b".split(".") → []（. 是正则任意字符，全匹配分割成空）！
         *      要 split("\\.") 或 Pattern.quote(".")。
         *    - 大量 split 性能：预编译 Pattern + split。
         *
         * 💡 CSV 解析：
         *    简单 CSV 用 split(",")，但含逗号/引号的复杂 CSV 需专门库（如 OpenCSV）。
         *    别用正则解析复杂结构化数据（JSON/XML/CSV），用专门解析器。
         *
         * 扩展：Pattern.split
         *    Pattern p = Pattern.compile("[,;]");
         *    p.split("a,b;c") → 复用预编译 Pattern，比 String.split 高频更快。
         *
         * 扩展：String.join 反向操作
         *    String.join(",", "a","b","c") → "a,b,c"。
         *    StringJoiner 更灵活（前后缀、分隔符）。
         */


        // ==================== 练习6：综合 - 日志解析 ====================
        System.out.println("\n========== 练习6 ==========");
        String[] logs = {
            "2026-06-21 10:30:45 ERROR 用户登录失败: id=1001",
            "2026-06-21 10:31:00 INFO 用户1001登录成功",
            "2026-06-21 10:32:15 WARN 接口响应慢: 250ms"
        };
        // 分组：时间 级别 消息
        Pattern logPattern = Pattern.compile(
            "(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}) (ERROR|WARN|INFO) (.*)");
        for (String log : logs) {
            Matcher lm = logPattern.matcher(log);
            if (lm.matches()) {
                System.out.println("时间: " + lm.group(1));
                System.out.println("级别: " + lm.group(2));
                System.out.println("消息: " + lm.group(3));
                System.out.println("---");
            }
        }

        /*
         * 📚 综合：日志解析（分组提取）：
         *
         * 正则 (\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}) (ERROR|WARN|INFO) (.*)
         *    第1组：日期时间（\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}）
         *    第2组：级别（ERROR|WARN|INFO，| 表示或）
         *    第3组：消息（.* 匹配剩余所有）
         *
         * matches + group：
         *    matches 整体匹配，匹配后 group(1)/group(2)/group(3) 取各捕获组。
         *    group(0) 是整体匹配，group(1+) 是捕获组（按左括号顺序）。
         *
         * 为什么 (.*) 能匹配冒号后内容？
         *    .* 是贪婪匹配任意字符（除换行）零或多次。
         *    日志消息部分 "用户登录失败: id=1001" 包含冒号空格，
         *    .* 能匹配（. 匹配任意字符含冒号）。
         *    贪婪 .* 匹配到行尾，所以消息完整提取。
         *
         *    但注意：若消息含换行，.* 默认不匹配换行。
         *    要匹配换行用 Pattern.DOTALL 标志（.* 匹配含换行）。
         *
         * (ERROR|WARN|INFO) 选择分支：
         *    | 表示或，匹配 ERROR 或 WARN 或 INFO。
         *    在字符类外用，注意优先级（用括号明确）。
         *
         * group 编号：
         *    按左括号出现顺序编号。
         *    复杂正则用命名组（?<name>...）提升可读性。
         *
         * 解析多行：
         *    每行用 matches 整体匹配，提取三部分。
         *    不匹配的行（格式不符）lm.matches() 返回 false，跳过。
         *
         * ⚠️ 注意：
         *    - matches 要求整行匹配，消息部分 .* 要能匹配到行尾。
         *    - 若日志格式多变（消息含特殊结构），正则要调整。
         *    - 大日志文件流式逐行解析，别一次性读入。
         *
         * 💡 日志解析应用：
         *    - 日志分析（找 ERROR、统计、告警）
         *    - ELK（Elasticsearch+Logstash+Kibana）日志平台
         *    - 结构化日志（JSON 日志）比文本日志更易解析
         *
         * 生产日志建议：
         *    - 用结构化日志（JSON），不用正则解析（脆弱）。
         *    - 日志框架（Logback）配置 JSON 格式输出。
         *    - 关键字段（时间/级别/traceId）结构化，便于检索。
         *
         * 扩展：命名捕获组
         *    Pattern.compile("(?<time>\\S+ \\S+) (?<level>\\w+) (?<msg>.*)")
         *    lm.group("time") / group("level") / group("msg")
         *    按名取，比 group(1) 可读，复杂正则推荐。
         *
         * 扩展：Pattern 标志
         *    Pattern.CASE_INSENSITIVE：忽略大小写
         *    Pattern.MULTILINE：^ $ 匹配每行（非整体）
         *    Pattern.DOTALL：. 匹配换行
         *    Pattern.compile("regex", Pattern.CASE_INSENSITIVE)
         *
         * ⚠️ ReDoS（正则灾难）：
         *    复杂正则（嵌套量词如 (a+)+b）在特定输入下指数级回溯，卡死。
         *    避免复杂回溯正则，用简单正则或专门解析器。
         *    安全敏感场景限制正则复杂度/超时。
         *
         * 💡 正则是强大但易错的工具：
         *    - 简单匹配/提取/校验：正则合适。
         *    - 复杂结构化数据（JSON/XML/HTML）：用专门解析器，别用正则。
         *    - 测试正则边界（空串、特殊字符、超长输入）。
         *
         * 高级篇（30-42）至此完成！
         * 反射/注解/Lambda/Stream/Optional/JVM/类加载/字节码/调优/网络/正则——
         * 这些是 Java 高级特性的核心，理解后能看懂框架源码、排查性能、应对面试。
         * 接下来进入企业开发篇（JDBC/MyBatis/Maven/Spring 等）实战应用。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }
}
