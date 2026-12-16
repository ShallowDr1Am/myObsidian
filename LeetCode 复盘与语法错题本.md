# LeetCode 错题本

> 一行一条 · 表格速查

## 语法 · JS 肌肉记忆

| 错 | 对 |
|---|---|
| `let j` | `int j`（声明带类型） |
| `===` | `==`（Java 没有全等） |
| `[i,j]` / `arr.add` | `new int[]{i+1,j+1}`（无数组字面量） |
| `int[] a = Arrays.sort(x)` | `Arrays.sort(x)`（void，原地排序） |
| `for(i, i<n, i++)` | `for(i=0; i<n; i++)`（三段用分号） |
| 语句漏分号 | 结尾补 `;` |
| `int left=right=0` | `int left=0, right=0`（每个变量先声明） |
| `list.sort()` | `Collections.sort(list)`（List 无无参 sort） |
| `list.remove(int值)` | 按索引删了！`remove(Integer.valueOf(x))` 才按值 |
| 杂字符 `Ï`（输入法，Day9/13 重复） | 删非 ASCII 杂字符，报「不是语句」 |
| void 方法 return 值（Day15/18 重复） | void 只能 `return;`；原地改完直接结束 |
| 返回 List 当 int[] | 转 int[]：循环填或 toArray，类型要匹配 |
| `Arrays.stream(a).sorted()` | 不改原数组(返回新流)；原地用 `Arrays.sort(a)` |

## 逻辑

| 坑 | 正确做法 |
|---|---|
| 两遍哈希会自己配自己 (002) | 改一遍「先查再存」，天然避免 |
| `Integer==` 比的是引用 (003) | 比值要用 `equals` |
| if 不带 else，指针不动死循环 (004) | 对撞指针每轮必须移动一边 |
| `MIN_VALUE`+`Math.min` 永不更新 (005) | 用「绝对差更小」追踪最接近 |
| 接雨水套用容器取 max (006) | 容器取 max；雨水逐柱求和，水位看历史最高 |
| 方向反 / i 从 1 / j=0 (007/008) | 和大砍右、和小砍左；i 从 0、j 指末尾 |
| 算好了 max/best 却 return 0/sum | 返回追踪变量 max/best，别返回过程变量 |
| Kadane 条件看 max / max+= 累加 | 条件 sum>0(前段有益?)；max=Math.max(max,sum) 后置 |
| 轮转=与固定 nums[k] 交换/按奇偶调首尾 | 轮转是每元素移到 (i+k)%n；三次反转，与奇偶无关，先 k%=n |
| 前缀积乘 nums[i] / 右积取 get(n-i) | 左积乘 nums[i-1] 不含自身；倒存右积取 get(n-1-i) |
| 缺失正数：排序/temp数组/无守卫 | 原地哈希 x 归位 x-1(不开数组)，nums[i]-1 先判 1..n，扫错位 return i+1 |
| 标记数组 new int[] 默认0却用0当标记 | 初值须非标记值(fill 1)或用 boolean 默认false |
| Kadane 重置0后还 if(sum>0)才加 | 丢负前缀为0后无条件 sum+=x，否则漏元素全返0 |
| 螺旋 right=length/守卫反/↑抄底部行 | right=length-1；←前判top<=bottom、↑前判left<=right；↑走matrix[i][left] |
| 窗口不滑动 / flag 被覆盖 | 内层 charAt(i+j)；任一不符 false+break |
| 异位词只查存在不查个数 | 比计数数组，containsKey 不够 |
| 下标基准混（438 vs 167） | 438 返回 0-based i；167 才 +1 |
| 暴力双层循环和前缀和 map 混用 | 分开：暴力双层不用 map；前缀和单层 + map{0:1} |
| 跳位版 else 不推进 right / 跳 left 缺守卫 | 每字符都 put+right++；跳须 last.get(c)>=left |
| 窗口最大过期后不知次大 (011) | 单调队列存候选递减，队首过期次大顶上，无需重排 |
| 用 values().equals 判覆盖 (012) | 集合视图按引用比恒 false；要逐字符比个数 |
| 每起点重建计数暴力扫 (012) | 单窗口增量进加出减 + missing 判覆盖，O(n) |

## 复盘

| 天 | 题 | 我的差距 | 自评 | 复习 |
|---|---|---|---|---|
| 001 | 两数之和 | 没想到用哈希把查找降到 O(1) | __ | 11-20/22/26 |
| 005 | 盛水容器 | 漏写 else r--，导致死循环 | __ | 11-26/28 · 12-02 |