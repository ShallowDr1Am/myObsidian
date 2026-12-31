# LeetCode 错题本

> 一行一条 · 表格速查 · 用画面记坑

## 语法 · JS 肌肉记忆

| 💥 坑                          | ✅ 对                                     |
| ----------------------------- | --------------------------------------- |
| `let j`（JS 口音）                | 🪪 Java 要户口：`int j`，变量带类型身份证            |
| `===`                         | Java 没有三胞胎等号，用 `==`                     |
| `[i,j]` / `arr.add`           | 数组没字面量：`new int[]{i+1,j+1}`             |
| `int[] a=Arrays.sort(x)`      | sort 是工人不是工厂：void 原地干，没返回值接             |
| `new` 当变量名 | new 是关键字不能做名字，换 cur/head2 |
| `ListNode t = {val:1,next:null}` | JS 对象字面量；Java 要 `new ListNode(1)`，next 默认 null |
| `while(k--)` 当条件 | Java 的 int 不能当 boolean，改 `for(i<k)` |
| `a ? b : c` 条件是对象 | Java 三目条件必须 boolean：`x != null ?` |
| `list[i]` 取 List 元素 | List 用 `.get(i)`，方括号只给数组 |
| `Map<Node,Integer>` 却 put Node 值 | 泛型要匹配；复制链表用 `Map<旧节点,新节点>` |
| `for(i, i<n, i++)`            | 三节车厢用分号连：`for(i=0;i<n;i++)`             |
| 语句漏分号                         | 句末画句号 `;`                               |
| `int left=right=0`            | 一人一个身份证：`int left=0,right=0`            |
| `list.sort()`                 | List 没无参 sort：`Collections.sort(list)`  |
| `list.remove(int)`            | 💥 传数字=按座位号删！按值删要包 `Integer.valueOf(x)` |
| 杂字符 `Ï`（Day9/13 重复）           | 输入法混进外文，删非 ASCII                        |
| void return 值（Day15/18/20 屡犯） | 🚫 void=不汇报的工人，干完就走，只 `return;`         |
| 返回 List 当 int[]               | 装的是篮子要的是箱子：转 int[]                      |
| `stream(a).sorted()`          | 复印≠搬原件：返回新流原数组不动；原地 `Arrays.sort(a)`    |

## 逻辑

| 💥 坑（画面） | ✅ 正确做法 |
|---|---|
| 相亲配到自己：两遍哈希 (002) | 一遍「先查再存」，天然不配自己 |
| 比身份证不比脸：`Integer==` (003) | `==` 比引用(证件)，`equals` 比值(脸) |
| 门口互让：if 不带 else (004) | 对撞指针每轮必须动一边 |
| 从地板 limbo：MIN_VALUE+Math.min (005) | 永不更新；用「绝对差更小」追踪最接近 |
| 拿杯子接雨：雨水套容器 max (006) | 容器取 max；雨水逐柱求和，水位看历史最高 |
| 方向盘打反 (007/008) | 和大砍右、和小砍左；i 从 0、j 指末尾 |
| 会计算完交白卷：return 0/sum | 返回追踪的 max/best，别返回过程变量 |
| 裁判兼球员：Kadane 看 max/max+= | sum 决策(sum>0)、max 只记账 =Math.max(max,sum) 后置 |
| 两人换座≠全体挪位：轮转交换固定 nums[k] | 轮转=每元素移到 (i+k)%n；三次反转，先 k%=n |
| 合影把自己算进去：前缀积乘 nums[i] | 左积乘 nums[i-1] 不含自身；倒存右积 get(n-1-i) |
| 另建教室：缺失正数开 temp/无守卫 | 原地哈希 x 坐 x-1，先判 1..n，扫错位 return i+1 |
| 全班默认举手：new int[] 全0当标记 | 初值须非标记(fill 1)或 boolean 默认 false |
| 卸下包袱还不干活：Kadane 重置0后 if(sum>0)才加 | 丢负前缀后无条件 sum+=x，否则漏元素全返0 |
| 螺旋三坑：right=length/守卫反/↑抄底部行 | right=length-1；←前判还有行、↑前判还有列；↑走 matrix[i][left] |
| 只起身没转身：旋转只转置 | 90°=转置+行翻，两步缺一不可 |
| 逐间搜房：矩阵双层暴力 | 右上 Z 搜索：大左小下，每步排除一行/列，O(m+n) |
| 0 号也是座位：j>0 漏第0个（Day16/21） | 含第0个用 j>=0 |
| 一把钥匙开两把锁：swap(i,j) 干转置+行翻 | 两种交换不同，内联或 4 坐标助手 |
| 从对方站的地方出发：相交换到 pB/pA | 换对方头 headB/headA，路程相等才相遇 |
| 换完头还接着走 .next | 换头=本轮全部动作，下一轮才走；用三目 a==null?head:a.next 合成一句 |
| 盯起点不盯走路人：反转 while(head!=null) | 判 cur!=null，head 不动会 NPE |
| next 在循环外只存一次 | next=cur.next 必须放循环内每轮重存，否则死循环+空链NPE |
| 快慢指针直接 fast.next.next | 先判 fast 和 fast.next 都非空再走两步，否则 NPE |
| 加法链表：cur 初始 null / 两边都取 val / 循环不含进位 | 哑节点起头；空的一边当 0；循环条件 l1 或 l2 或 carry |
| K 组翻转直接翻整条剩余 | 先走到第 k 个切断(kth.next=null)，翻完再把原头接回 groupNext |
| 复制链表循环里改同一个节点 | 每轮 `new Node` 加进 map/list；head 另存别走到底 |
| 比地址不比内容：回文用 equals 比节点 | ListNode 没重写 equals=比地址；比 val，两指针各走，p2!=null 结束 |
| 窗户是死框：窗口不滑动/flag 覆盖 | 内层 charAt(i+j)；任一不符 false+break |
| 只问有没有不数个数：异位词 containsKey | 比计数数组，存在≠个数 |
| 两把尺子零点不同：438 vs 167 | 438 返回 0-based i；167 才 +1 |
| 一锅炖两套菜谱：暴力+前缀 map 混用 | 暴力双层不用 map；前缀单层 + map{0:1} |
| 跳位版有岔路：else 不推进 right | 一条路走到底：每字符 put+right++；跳须 last>=left |
| 大王过期谁顶班：窗口最大 (011) | 单调队列递减，队首过期次大顶上，无需重排 |
| 比购物清单长相：values().equals (012) | 集合视图按引用比恒 false；逐字符比个数 |
| 每次重新盘点全仓：每起点重建 (012) | 单窗口进加出减 + missing 判覆盖 O(n) |

## 图形速记

反转链表（盯走路的 cur）：
```
null ← 1 ← 2 ← 3      prev 追 cur，逐个掉头
         cur→ 走完返回 prev(=3)
```

相交链表（走完换对方头，路程拉平）：
```
A: a1→a2↘
         c1→c2→null   pA:A→B, pB:B→A
B: b1↗                同走 a+b+c 步 → c1 相遇
```

单调队列（递减，队首=最大）：
```
[5,3,1] 来4 → 尾弹1,3 → [5,4]
 队首过期走 → 次大顶上，不重排
```

前后缀积（左×右，不含自身）：
```
nums [1, 2, 3, 4]
左积 [1, 1, 2, 6]   ← i 左边
右积 [24,12,4, 1]   ← i 右边
ans  [24,12,8, 6]   = 左×右
```

旋转 90°（转置+行翻，两步）：
```
1 2 3   转置  1 4 7   行翻  7 4 1
4 5 6  ───→  2 5 8  ───→  8 5 2
7 8 9        3 6 9        9 6 3
```

螺旋（四边界收缩）：
```
→→→↓
↑  ↓     右→下→左→上
↑←←↓     走完一条边缩一圈
```

0 号也是座位（j>=0）：
```
下标 [0][1][2][3]
j>0  ↑漏掉0号!  用 j>=0
```

原地哈希（值 x 坐 x-1）：
```
[1, _, 3, 4]  扫第一个错位
    ↑下标1≠2 → 缺失 2
```

## 算法思路流程

> Mermaid 流程图：Typora / Obsidian / VS Code / GitHub 可直接渲染成图。

### 变长滑动窗口
```mermaid
flowchart TD
    A["右指针扩一格纳入"] --> B{"窗口满足条件?"}
    B -->|否| A
    B -->|是| C["记录答案, 左指针收缩"]
    C --> D{"收缩后仍满足?"}
    D -->|是| C
    D -->|否| A
```

### Kadane 最大子数组和
```mermaid
flowchart TD
    A["取当前元素 x"] --> B{"sum 大于 0 ?"}
    B -->|是·前段有益| C["sum += x 接上"]
    B -->|否·前段拖累| D["sum = x 另起"]
    C --> E["max 取 max 与 sum 较大者"]
    D --> E
    E --> F{"还有元素?"}
    F -->|是| A
    F -->|否| G["返回 max"]
```

### 单调队列（窗口最大）
```mermaid
flowchart TD
    A["新下标 i 到来"] --> B{"队首下标 已过期?"}
    B -->|是| C["弹出队首"] --> B
    B -->|否| D{"队尾值 小于等于 新值?"}
    D -->|是·被压制| E["弹出队尾"] --> D
    D -->|否| F["i 入队尾"]
    F --> G{"窗口已满?"}
    G -->|是| H["答案 = 队首值"]
    G -->|否| I["跳过"]
```

### 矩阵 Z 搜索（右上出发）
```mermaid
flowchart TD
    A["从右上角出发"] --> B{"当前值 等于 target?"}
    B -->|是| C["返回 true"]
    B -->|否| D{"当前值 大于 target?"}
    D -->|是·太大| E["左移 j--"] --> F{"越界?"}
    D -->|否·太小| G["下移 i++"] --> F
    F -->|否| B
    F -->|是| H["返回 false"]
```

### 反转链表
```mermaid
flowchart TD
    A["prev=null, cur=head"] --> B{"cur 非空?"}
    B -->|否| C["返回 prev"]
    B -->|是| D["先存 next = cur.next"]
    D --> E["cur.next = prev 掉头"]
    E --> F["prev = cur"]
    F --> G["cur = next"]
    G --> B
```

## 复盘

| 天 | 题 | 我的差距 | 师评 | 复习 |
|---|---|---|---|---|
| 001 | 两数之和 | 没想到用哈希把查找降到 O(1) | __ | 11-20/22/26 |
| 005 | 盛水容器 | 漏写 else r--，导致死循环 | __ | 11-26/28 · 12-02 |