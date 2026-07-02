/**
 * 答案与详细讲解：Git
 *
 * 目标：深入浅出、具体易懂，让你快速理解 Git 怎么管理版本、怎么用分支。
 * 说明：Git 是命令行工具，用注释展示命令 + Java 模拟提交历史（可编译运行）。
 */

import java.util.*;

public class Sol47 {

    // ============ 练习6 的 Commit 模型 ============
    // Git 的提交本质：一个不可变快照，记录 parent（父提交）形成链
    static class Commit {
        String hash;                    // 提交哈希（Git 用 SHA-1，这里简化）
        String message;                 // 提交说明
        List<Commit> parents = new ArrayList<>();   // 父提交（普通1个，合并2个）

        Commit(String hash, String message, Commit... parents) {
            this.hash = hash;
            this.message = message;
            for (Commit p : parents) this.parents.add(p);
        }
    }

    public static void main(String[] args) {

        // ==================== 练习1：三个区 ====================
        System.out.println("========== 练习1 ==========");

        // Git 四个区与数据流转：
        //   工作区（Working Directory）
        //       ↓ git add（挑选要提交的）
        //   暂存区（Staging / Index）
        //       ↓ git commit（快照入库）
        //   版本库（Repository，.git 目录）
        //       ↓ git push
        //   远程仓库（Remote，GitHub/GitLab）
        System.out.println("工作区 --add--> 暂存区 --commit--> 版本库 --push--> 远程");

        /*
         * 🔑 为什么有暂存区？
         *    让你"挑选"要提交的改动。
         *    比如你改了 3 个文件，只想提交其中 2 个 → git add 那 2 个，commit 只含这 2 个。
         *    没有暂存区，只能一次提交所有改动，没法精细控制。
         *
         * 类比：
         *    工作区 = 工作台（你在上面改东西）
         *    暂存区 = 购物车（选好要结账的商品放这，可挑）
         *    版本库 = 仓库货架（结账入库，成为历史）
         *    远程 = 总部仓库（同步过去）
         *
         * git add 像把商品放进购物车，git commit 像结账上架，git push 像同步到总部。
         * 你可以只挑部分商品结账（部分提交），灵活。
         *
         * 🔑 git 的核心数据模型：
         *    每次 commit 是一个"快照"（整个项目的状态），不是差异。
         *    commit 之间用 parent 链连接，形成历史图。
         *    分支只是指向某个 commit 的指针（轻量）。
         *    （练习6 模拟这个模型。）
         *
         * 🔑 扩展：三个区的查看
         *    git status：看哪些文件在哪个区（未跟踪/已改未add/已add未commit）。
         *    git diff：工作区 vs 暂存区（还没 add 的改动）。
         *    git diff --staged：暂存区 vs 版本库（add 了还没 commit）。
         *    看清状态再决定下一步操作。
         *
         * 🔑 扩展：HEAD
         *    HEAD 是指向当前分支的指针，分支指向 commit。
         *    HEAD → main → commitC（当前在 main 分支，指向 C）。
         *    checkout 切换分支 = 移动 HEAD。
         */


        // ==================== 练习2：基本命令 ====================
        System.out.println("\n========== 练习2 ==========");

        // 初始化/克隆：
        //   git init                    新建本地仓库
        //   git clone <url>              克隆远程仓库（带完整历史）
        // 日常三连（最常用）：
        //   git add <file> 或 git add .  工作区→暂存区
        //   git commit -m "说明"          暂存区→版本库
        //   git push                      版本库→远程
        // 查看：
        //   git status                    看状态
        //   git log --oneline             看历史
        //   git diff / git diff --staged  看改动
        // 撤销：
        //   git restore <file>            丢弃工作区改动（未 add）
        //   git restore --staged <file>   移出暂存区（已 add 未 commit）
        // 同步：
        //   git pull   = git fetch + merge   拉取并合并
        //   git fetch                          只拉取不合并（更安全）
        System.out.println("(命令见注释)");

        /*
         * 🔑 pull 和 fetch 区别：
         *    git fetch：只从远程下载数据到本地，不改动你的工作区/分支。
         *              你可以 git log 看远程有啥变化，再决定要不要合并。
         *              更安全（先看后合）。
         *    git pull：= fetch + merge，拉取并自动合并到当前分支。
         *              一步到位，但可能产生冲突或合并提交（不自知）。
         *
         * 建议：用 git fetch + git merge（或 rebase）替代直接 pull，更可控。
         *    或 git pull --rebase（拉取后 rebase，保持线性历史）。
         *
         * 类比：fetch 像"只看看快递到了没"（不拆），pull 像"拆快递并放好"（自动合并）。
         *
         * 🔑 commit 是本地操作：
         *    commit 只在本地版本库记录，不联网。
         *    push 才同步到远程。
         *    所以你可以离线多次 commit，联网后一次 push。
         *    （SVN commit 必须联网，Git 分布式的优势。）
         *
         * 🔑 撤销操作的层次：
         *    未 add：git restore 丢弃工作区改动。
         *    已 add 未 commit：git restore --staged 移出暂存区（回到未 add）。
         *    已 commit 未 push：git reset --soft HEAD~1 撤销提交（改动保留到暂存区）。
         *    已 push：难撤销（已共享），用 git revert 新建反向提交（不改历史）。
         *    原则：越早撤销越容易，push 后只能 revert（别 reset 改历史）。
         *
         * 🔑 扩展：git log 查看历史
         *    git log：完整历史。
         *    git log --oneline：每提交一行（简洁）。
         *    git log --graph：分支图（看分叉合并）。
         *    git show <hash>：看某次提交的改动。
         *
         * 🔑 扩展：git stash
         *    临时存当前改动（不 commit），切到别的分支干活，回来 git stash pop 恢复。
         *    适合"改到一半要切分支处理紧急问题"。
         */


        // ==================== 练习3：分支 ====================
        System.out.println("\n========== 练习3 ==========");

        // 分支操作：
        //   git branch                    查看分支（* 是当前）
        //   git branch dev                创建 dev 分支
        //   git checkout dev 或 git switch dev    切换到 dev
        //   git checkout -b feature-x     创建并切换（一步）
        //   git branch -d dev              删除分支
        //   git merge dev                  把 dev 合并到当前分支
        // 分支策略：
        //   main（稳定主线，生产代码）
        //   develop（开发集成）
        //   feature/*（功能开发）
        //   hotfix/*（紧急修复）
        //   release/*（发布准备）
        System.out.println("(分支命令与策略见注释)");

        /*
         * 🔑 为什么不在 main 直接改？
         *    1. 保护主线：main 是稳定的生产代码，直接改可能引入未完成的代码。
         *    2. 并行开发：多人/多功能在各自分支开发，互不干扰。
         *    3. Code Review：分支→PR→review→合并，保证质量。
         *    4. 随时回退：分支实验失败，删分支即可，main 不受影响。
         *
         * 工作流（GitHub Flow，现代常用）：
         *    1. 从 main 拉分支 feature-x。
         *    2. 在分支开发，频繁 commit/push。
         *    3. 完成 → Pull Request（PR）。
         *    4. Code Review 通过 → 合并到 main。
         *    5. 删分支，部署 main。
         *
         * 🔑 分支为什么轻量？
         *    Git 分支只是指向某个 commit 的指针（一个文件存 41 字节哈希）。
         *    创建分支 = 写一个指针，不复制代码。
         *    切换分支 = 移动 HEAD + 更新工作区到该 commit。
         *    所以 Git 分支秒级创建/切换（SVN 分支要复制目录，重）。
         *
         * 类比：分支像"平行宇宙"——main 是主宇宙，feature-x 是分支宇宙，
         *       各自演化，最后 merge 把分支宇宙的成果合并回主宇宙。
         *
         * 🔑 扩展：标签 tag
         *    git tag v1.0：标记某 commit 为版本号（发布用）。
         *    tag 不可变（指向固定 commit），分支会移动。
         *    发布版本打 tag（如 v1.0.0），方便回溯。
         *
         * 🔑 扩展：远程分支
         *    origin/main 是远程 main 的本地镜像。
         *    git fetch 更新远程分支镜像，git merge origin/main 合并。
         *    本地 main 和 origin/main 可能不同步（fetch 后才同步镜像）。
         */


        // ==================== 练习4：merge vs rebase ====================
        System.out.println("\n========== 练习4 ==========");

        // merge（保留分叉历史，产生合并提交 M）：
        //   A---B---C (main)
        //        \
        //         D---E (feature) → git checkout main; git merge feature
        //   结果：A---B---C---M (main)，M 有两个 parent（C 和 E）
        //
        // rebase（线性历史，挪到最新后）：
        //   A---B---C (main)
        //        \
        //         D---E (feature) → git checkout feature; git rebase main
        //   结果：A---B---C---D'---E' (feature 的提交重应用到 C 后)
        //   再 git checkout main; git merge feature → fast-forward 线性
        System.out.println("(merge/rebase 历史图见注释)");

        /*
         * 🔑 merge vs rebase 核心区别：
         *
         * merge：保留完整历史（分叉轨迹）。
         *    产生合并提交 M（两个 parent）。
         *    优点：历史真实（谁在分支上做了啥清晰）。
         *    缺点：历史有分叉，图复杂。
         *    适合：公共分支合并（团队协作，保留真相）。
         *
         * rebase：把分支提交"挪到"目标最新点之后，变线性。
         *    不产生合并提交（fast-forward）。
         *    优点：历史干净线性。
         *    缺点：改写了分支提交的"基"（历史不再是原来的时间线）。
         *    适合：个人分支整理（提交前美化）。
         *
         * 黄金法则：别 rebase 已 push 的公共分支！
         *    rebase 改写历史（提交 hash 变），已 push 的分支别人基于旧 hash 开发，
         *    你 rebase 后 push，别人 pull 冲突混乱（历史分叉）。
         *    只 rebase 自己的本地分支（未共享的）。
         *
         * 类比：
         *    merge 像"两条河汇合"（保留支流轨迹，有汇合点 M）。
         *    rebase 像"把支流接到主流下游"（变成一条河，但支流的位置变了）。
         *
         * 什么时候用 rebase？
         *    - 个人分支合并前整理提交（让历史干净）。
         *    - git pull --rebase（拉取时 rebase，保持线性）。
         *    - 绝不 rebase 已 push 的公共分支。
         *
         * 🔑 fast-forward merge：
         *    如果 main 没新提交，合并 feature 时 main 指针直接前移到 feature 末端（无合并提交）。
         *    历史线性。rebase 后 merge 通常是 fast-forward。
         *    --no-ff 强制产生合并提交（保留分支痕迹）。
         *
         * 🔑 扩展：interactive rebase
         *    git rebase -i HEAD~3：交互式整理最近3个提交。
         *    可以：合并提交（squash）、改提交信息、删除提交、调顺序。
         *    提交前美化历史的利器（仅本地未 push）。
         *
         * 🔑 扩展：cherry-pick
         *    git cherry-pick <hash>：把某次提交"摘"到当前分支。
         *    适合：只取某个分支的一个提交（如 hotfix）。
         *    不合并整个分支，只取一个提交。
         */


        // ==================== 练习5：冲突解决 ====================
        System.out.println("\n========== 练习5 ==========");

        // 冲突标记（两人改了同一文件同一区域）：
        //   <<<<<<< HEAD
        //   我的改动（当前分支）
        //   =======
        //   feature 的改动
        //   >>>>>>> feature
        // 解决步骤：
        //   1. 手动编辑文件，保留正确内容，删掉 <<<<<<< ======= >>>>>>> 标记
        //   2. git add <file>        标记冲突已解决
        //   3. git commit             完成合并
        System.out.println("(冲突标记与解决见注释)");

        /*
         * 🔑 为什么会冲突？
         *    两人改了"同一文件的同一区域"。
         *    Git 不知该保留哪个，让你手动决定。
         *    （不同区域不冲突，Git 能自动合并。）
         *
         * 冲突标记三部分：
         *    <<<<<<< HEAD    当前分支的内容
         *    =======         分隔
         *    >>>>>>> feature 要合并的分支的内容
         *
         * 解决：手动选保留哪个（或合并两者），删标记，add+commit。
         *    IDE（IntelliJ/VSCode）有可视化工具，三栏对比，点选保留。
         *
         * 🔑 减少冲突的实践：
         *    - 小步提交：别攒一大堆再合并（冲突面大）。
         *    - 频繁同步：git pull --rebase 保持本地新（少累积差异）。
         *    - 模块拆分：不同人改不同模块（少碰同文件）。
         *    - 沟通：大改动提前沟通。
         *
         * 🔑 扩展：git mergetool
         *    git mergetool：启动配置的合并工具（如 meld/kdiff3）。
         *    可视化三栏（本地/合并/远程），比手动编辑标记方便。
         *    配置 git config --global merge.tool <tool>。
         *
         * 🔑 扩展：abort 放弃合并
         *    git merge --abort：放弃合并，回到合并前状态。
         *    冲突太难解决时，abort 重新来过。
         *
         * 🔑 扩展：冲突预防
         *    合并前先 git pull --rebase 同步最新。
         *    用 feature flag 或模块化减少同文件冲突。
         *    大型重构提前协调。
         */


        // ==================== 练习6：综合 - 提交历史模拟 ====================
        System.out.println("\n========== 练习6 ==========");

        // 构建 Git 提交历史 DAG（有向无环图）
        // main: A → B → C
        // feature: 从 B 分出 → D → E
        // merge: feature 合并回 main，产生 M（parent = C 和 E）
        Commit A = new Commit("a1", "初始化项目");
        Commit B = new Commit("b2", "添加用户功能", A);
        Commit C = new Commit("c3", "修复登录bug", B);        // main 在 C
        Commit D = new Commit("d4", "订单功能(分支)", B);       // feature 从 B 分出
        Commit E = new Commit("e5", "订单支付", D);              // feature 在 E
        Commit M = new Commit("m6", "合并订单功能", C, E);      // merge 提交，parent=C 和 E

        System.out.println("提交历史 DAG:");
        printHistory(M, 0, new HashSet<>());

        /*
         * 🔑 Git 怎么用 parent 链记录历史？
         *
         * 提交模型：
         *    每个 commit 记录 parent（父提交）。
         *    普通提交：1 个 parent（如 C 的 parent 是 B）。
         *    合并提交：2 个 parent（如 M 的 parent 是 C 和 E，两条线汇合）。
         *    初始提交：0 个 parent（A）。
         *    顺着 parent 链往回走，就是历史。
         *
         * 分支：
         *    分支是指向某 commit 的指针（如 main → C，feature → E）。
         *    创建分支 = 写个指针，不复制代码（轻量）。
         *    切换分支 = 移动 HEAD + 更新工作区。
         *
         * 合并提交 M 的两个 parent：
         *    第一个 parent（C）：合并前 main 的位置。
         *    第二个 parent（E）：被合并的 feature 末端。
         *    M 把两条线汇合，历史是 DAG（有向无环图）。
         *
         * 类比：提交链像"家谱"——每个 commit 是一代，parent 是上一代，
         *       分支是不同支系，merge 是两支联姻（后代有两个父系）。
         *
         * 🔑 Git 数据不可变：
         *    commit 一旦创建不可改（hash 由内容决定）。
         *    改历史（rebase/amend）会生成新 hash 的提交（不是改原提交）。
         *    所以 push 后改历史危险（原提交还在别人那）。
         *
         * 🔑 Git 高效的秘密：
         *    - 快照而非差异（存完整状态，用哈希去重共享未变文件）。
         *    - 本地操作（不联网，快）。
         *    - 哈希寻址（内容相同 hash 相同，自动去重）。
         *    大仓库也快（Git 的设计精髓）。
         *
         * 🔑 扩展：git 内部对象
         *    blob：文件内容。
         *    tree：目录结构（指向 blob 和子 tree）。
         *    commit：提交（指向 tree + parent + 元信息）。
         *    tag：标签（指向 commit + 标签信息）。
         *    全部用 SHA-1 哈希寻址，内容相同则哈希相同（去重）。
         *    理解这些对象就看懂 Git 内部。
         *
         * 🔑 扩展：reflog
         *    git reflog：记录 HEAD 的所有移动（包括 reset/rebase）。
         *    即使 reset 删了提交，reflog 还有记录，可恢复（90天保留）。
         *    "误删救命稻草"。
         *
         * 🔑 总结 Git 核心（一图记忆）：
         *   工作区 --add--> 暂存区 --commit--> 版本库 --push--> 远程
         *   commit = 快照 + parent 链（历史 DAG）
         *   分支 = 指向 commit 的指针（轻量）
         *   merge 保留分叉（合并提交两 parent），rebase 线性（别 rebase 公共分支）
         *   冲突：手动解决标记，add+commit
         *   工作流：分支→PR→review→合并
         *
         * 至此 Git 核心讲完。
         * 记住：Git = 分布式版本控制，三个区 + 快照链 + 轻量分支。
         * 下节课 JUnit（单元测试）。
         *
         * 注意：扩展为深度参考，掌握核心
         * （三个区/命令/分支/merge vs rebase/冲突/工作流）即可。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ============ 练习6 打印提交历史（DFS，处理合并的两 parent）============
    static void printHistory(Commit c, int depth, Set<String> visited) {
        if (c == null || visited.contains(c.hash)) return;
        visited.add(c.hash);
        System.out.println("  ".repeat(depth) + c.hash + " " + c.message
                + (c.parents.size() > 1 ? " (合并: " + c.parents.size() + " parent)" : ""));
        for (Commit p : c.parents) printHistory(p, depth + 1, visited);
    }
}
