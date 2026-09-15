Claude、Codex 与 DeepSeek 怎么选？

> 作为纯计算的研究工作者，总是会忧虑不同的方案对结果的影响。这次我看了《SemiAnalysis 这篇长文和配套视频》下面给出他们的结论

# 【TLDR | 太长不看版】

SemiAnalysis 这篇长文和配套视频最核心的判断是：AI 编程助手不能只看模型跑分，要看它在真实项目里怎么完成任务。模型能力、IDE/CLI 工具链、上下文管理、token 效率和任务总成本，已经绑在一起，单独比较“裸模型”意义越来越小。

**DeepSeek V4 的结论要说直白一点：它和 OpenAI、Anthropic 的闭源前沿模型仍有明显差距，尤其还没有替代高端团队的核心编码工作流。** 但它的重要性不在于“马上打赢闭源模型”，而在于工程能力：长上下文架构、开源权重、技术报告，以及 DeepEP、DeepGEMM、FlashMLA 等底层库，会继续影响整个开源推理生态。

**一般项目的实用分工也很清楚：从 0 到 1，尤其是需求模糊、要搭框架、要理解人类潜台词的阶段，Claude Code 仍然更合适；项目跑起来以后，进入代码审查、bug 修复、文档整理、复杂数据结构推理等窄任务时，再切到 Codex/GPT-5.5 往往更划算。** Codex 更像一个严谨但偏字面化的工程师，Claude 更像一个会猜你真实意图的搭子。

真正的关键指标已经不是“每百万 token 多少钱”，而是 **完成一个真实任务到底花多少钱、花多久、返工多少次**。基准测试依然要看，但必须把 harness、工具调用、上下文检索和缓存策略一起算进去；否则你看到的是模型考试成绩，不是项目交付能力。

> **主笔怀疑论点评：** 这两份材料提醒我们，不要把“开源很重要”误读成“开源已经追平闭源”，也不要把“Codex 在某些任务更强”误读成“Claude Code 可以退休”。更现实的用法是按项目阶段分工：Claude 负责把模糊需求变成可跑的初版，Codex 负责在已有结构里做更精确的修补、审查和推理。模型崇拜没什么用，工作流选型才有用。

# 【全文精译与深度解析】

> 说明：本文基于 SemiAnalysis 文章《The Coding Assistant Breakdown: More Tokens Please》和视频《AI编码模型哪家强》做二手编译与评论。为适合公众号发布，以下不是逐字逐句全文搬运，而是按主题重写、翻译、压缩和点评。原始材料已保存在 `raw/` 目录。

原文开场就点出一个背景：自从 Claude Code 在 2 月被 SemiAnalysis 称为“拐点”之后，AI 编程模型进入密集发布期。

Opus、Mythos、Codex、Gemini、DeepSeek、Kimi、Qwen、GLM、MiniMax、Composer、Muse Spark……名字多到像模型厂商在玩报菜名。

但问题是：**这么多模型，到底谁真的能写代码？谁只是发布会 PPT 好看？**

![模型发布与价格/能力追踪图](https://substackcdn.com/image/fetch/$s_!3Wy7!,w_1456,c_limit,f_auto,q_auto:good,fl_progressive:steep/https%3A%2F%2Fsubstack-post-media.s3.amazonaws.com%2Fpublic%2Fimages%2Fef75e40e-4090-4254-85cb-a7af143a298e_1107x465.png)

## 一、GPT-5.5：OpenAI 终于杀回来了

SemiAnalysis 对 GPT-5.5 的态度很明确：OpenAI 在 AI 编程前沿梯队里重新站稳了。

这很关键。因为在之前一段时间里，SemiAnalysis 自己团队的主力工作流几乎清一色是 Claude Opus。OpenAI 的模型更多是通过 Cursor 这类包装工具间接使用，而不是工程师每天直接依赖的“主力搭子”。

GPT-5.5 改变了这个局面。SemiAnalysis 团队在 alpha 测试期间通过 Codex 和 API 使用 GPT-5.5，结论是：**Codex 终于不是陪跑了，而是可以和 Claude Code 按任务切换使用。**

但别急着喊“OpenAI 王炸”。

GPT-5.5 的 API 定价是每百万输入 token 5 美元、每百万输出 token 30 美元。这个价格比 GPT-5.4 高一截，也略高于 Opus 4.7。也就是说，OpenAI 这次不是靠便宜取胜。

它真正想卖的是一个新指标：**token efficiency，也就是 token 效率。**

过去大家看模型价格，喜欢问“每百万 token 多少钱”。但在真实编码任务里，这个指标很容易误导人。因为有的模型单价贵，但绕路少、读代码准、返工低，最后完成一个任务反而更便宜。

SemiAnalysis 的核心判断是：**未来 AI 编程的真实北极星指标，不是每 token 价格，而是每个任务的总成本。**

> **主笔吐槽/点评：** 这句话很朴素，但杀伤力很大。很多人买模型还停留在“输入多少钱、输出多少钱”的菜市场砍价阶段，可真实开发不是称斤卖菜。一个模型如果便宜但每次都要你返工三轮，那它不是省钱，是把你的工资换成了隐形 token 费。

GPT-5.5 还提供不同推理强度档位，从 non-reasoning 到 xhigh。推理强度越高，能力通常越强，但 token 消耗、延迟和费用也会上去。

这意味着未来使用 AI 编程助手，不再只是“选哪个模型”，而是要学会给任务分级：小修小补用低推理，复杂架构和疑难 bug 才值得开高推理。

## 二、Claude Opus 4.7：不是飞跃，但还是工程师心头好

Anthropic 的 Claude Opus 4.7 是 Opus 4.6 的替代版本。SemiAnalysis 的评价很有意思：它确实更好，但不是那种让人拍桌子的代际飞跃。

真正让工程师在意的，不只是模型原始能力，而是产品功能。

比如 Opus 4.7 增加了高分辨率图像支持，对前端开发尤其重要。模型可以看截图理解界面问题，而不是只靠开发者用文字描述“这个按钮歪了两像素”。

又比如它新增了更细的推理强度档位，允许用户在速度、成本和质量之间做更细的权衡。

但 SemiAnalysis 也指出一个很现实的问题：Opus 4.7 没有及时推出 fast mode。工程师已经愿意为速度多付钱，因为速度直接影响心流。

**AI 编程助手不是离线批处理工具，它越来越像 IDE 的一部分。慢，就会打断人。**

![Opus 相关性能与功能图](https://substackcdn.com/image/fetch/$s_!7nqO!,w_1456,c_limit,f_auto,q_auto:good,fl_progressive:steep/https%3A%2F%2Fsubstack-post-media.s3.amazonaws.com%2Fpublic%2Fimages%2F847872ae-0100-4fe7-9795-ab9a32bb7350_2048x1245.png)

更微妙的是分词器变化。Anthropic 承认新分词器可能让 token 使用量最多增加 35%。这在用户体感上，几乎就是一次隐性涨价。

另外，Claude Code 曾在 3 月到 4 月期间出现影响广泛的 bug。Anthropic 后来发布事后分析，承认多个问题影响了 Claude Code 用户数周。

SemiAnalysis 的一句话很关键：**当 harness 成为产品的一部分时，模型会替工具背锅。**

翻译成人话就是：用户不会区分“模型坏了”“CLI 坏了”“插件坏了”“上下文管理坏了”。用户只会说：Claude 今天不好用。

> **主笔吐槽/点评：** 这正是 AI agent 产品最难的地方。传统模型评测只看大脑聪不聪明，但真实产品还要看手脚、眼睛、记忆、工具箱、网络和账单系统。一个天才如果每天拿错文件、忘记上下文、乱调工具，在工程师眼里也只是个麻烦制造机。

## 三、DeepSeek V4：开源很强，但闭源前沿还没被掀翻

DeepSeek V4 的发布依然很有技术含量，但结论要先摆在前面：**它还没有追平 OpenAI 和 Anthropic 的闭源前沿模型。**

它包含 Pro 和 Flash 两个版本。Pro 是更大的前沿版本，Flash 则是更轻量的版本。SemiAnalysis 认可 DeepSeek 的工程能力，尤其是开源权重、技术报告，以及 DeepEP、DeepGEMM、FlashMLA 等生态库更新。

DeepSeek V4 最重要的方向是长上下文。它把上下文窗口拉到 100 万 token，并围绕长上下文做了压缩稀疏注意力、重压缩注意力等设计。原文提到，在 100 万 token 场景下，V4 Pro 相比 V3.2 的单 token 推理 FLOPs 和 KV cache 占用都有大幅下降。

这对大代码仓库很诱人。因为真实开发不是 LeetCode，一上来就是几十万行代码、历史包袱、文档、测试、配置和隐藏约束。

![DeepSeek V4 架构与长上下文图](https://substackcdn.com/image/fetch/$s_!FYBp!,w_1456,c_limit,f_auto,q_auto:good,fl_progressive:steep/https%3A%2F%2Fsubstack-post-media.s3.amazonaws.com%2Fpublic%2Fimages%2F97798772-78d3-4415-9666-b861589ae8f2_883x478.png)

不过，SemiAnalysis 的结论并不含糊：DeepSeek V4 是非常优秀的工程发布，会是闭源模型之外的低成本替代方案，但它还没有达到最前沿闭源模型的能力上限。

换句话说，DeepSeek 不是不强，而是 **强在工程体系，不是强到马上替代 Claude Code 或 Codex 的一线编码工作流**。它真正重要的地方，是把长上下文、推理优化、开源权重和底层算子库这些东西往前推了一步。对开发者生态来说，这比一张漂亮跑分表更有长期价值。

> **主笔吐槽/点评：** 开源模型的价值不能只用“是否打赢闭源第一名”来衡量。DeepSeek 这种发布真正厉害的地方，是把能力、权重和工程库扩散出去，让生态能自己长。但如果你问“今天我最难的生产代码交给谁”，那答案仍然会非常功利：谁少犯错、谁省时间、谁能接入我的工具链，就用谁。

## 四、Codex vs Claude Code：一个更会算，一个更懂人

整篇最有价值的部分，是 SemiAnalysis 团队对 Codex 和 Claude Code 的真实使用比较。这个结论可以说得更直接：

**一般项目从 0 到 1，优先用 Claude Code；项目已经有结构以后，再用 Codex 做审查、修 bug、补文档和处理复杂局部问题。**

他们的结论不是简单的“A 比 B 强”，而是任务分工发生了变化。

Codex 的优势在于：修改代码前会拉取更多上下文，尤其适合需要深度理解已有代码结构的任务。比如代码审查、bug 排查、解释代码、写文档、修改文档，以及处理复杂数据结构。

Claude Code 的优势则是：更会理解人类的真实意图。

这点非常重要。工程师给 AI agent 下指令时，经常不是严谨规格文档，而是随手一句：“帮我把这个改一下”“这里逻辑不对”“照着这个页面再做一个”。

Codex 往往更字面化，Claude 更容易补全潜台词。

SemiAnalysis 举了一个仪表盘测试：让 Opus 4.6 和 GPT-5.5 基于已有 tokenomics dashboard 创建新的 accelerator dashboard。Claude 更自然地复刻了主页和 tab 结构；Codex 如果没有明确要求，就忽略了主页。

但反过来，Codex 在数据准确性上更好。Claude 会出现更明显的数字幻觉，甚至把 NVIDIA GPU 放进 TPU 图表里。

所以一个很实用的工作流出现了：

**先用 Claude 做新项目、新功能的规划和原型搭建；再切到 Codex 做具体问题求解、bug 修复和数据结构推理。**

这才是成熟用户的用法：不是拜一个模型当神，而是把模型当不同性格的同事。

![Codex 与 Claude Code 对比图](https://substackcdn.com/image/fetch/$s_!zyzp!,w_1456,c_limit,f_auto,q_auto:good,fl_progressive:steep/https%3A%2F%2Fsubstack-post-media.s3.amazonaws.com%2Fpublic%2Fimages%2F8e45427c-0853-40b0-8f9a-be2aa5b76dd9_2048x624.png)

不过 OpenAI 还有短板：Codex 的 CLI、插件、桌面端、网页端和移动端体验，整体还没追上 Claude Code 的生态完整度。SemiAnalysis 提到，很多工程师需要 100 万上下文 fast mode、远程控制、沙盒插件，以及电脑和手机之间连续接管会话。

模型聪明只是第一步。**AI 编程战争打到最后，拼的是工作流入口。**

## 五、为什么 benchmark 越来越不可信？

SemiAnalysis 对 benchmark 的批评很犀利：厂商喜欢用一组看似客观的数字证明自己全球第一，但这些数字越来越难代表真实实用价值。

一个 benchmark 至少有三部分：任务、评分方式、工具套件。

早期的 MMLU 是多选题，适合测语言理解和知识，但早已接近饱和，而且题目本身也存在错误。后来的 HLE 更难、更专业，但也不等于真实工作场景。比如一些化学和生物题，答案甚至会和同行评审文献冲突。

编码领域的 SWE-bench 也一样。初代 SWE-bench 从开源仓库自动抓任务，问题描述模糊、测试用例不完备，导致正确答案可能被拒、错误答案可能蒙混过关。OpenAI 后来推出 SWE-bench verified，人工清洗后只剩 500 个任务，但污染、歧义和评测不公仍然没有完全解决。

![SWE-bench 示例图](https://substackcdn.com/image/fetch/$s_!rGxw!,w_1456,c_limit,f_auto,q_auto:good,fl_progressive:steep/https%3A%2F%2Fsubstack-post-media.s3.amazonaws.com%2Fpublic%2Fimages%2Ff43f3ea7-dc3f-4abc-bc72-318d17340c8a_1840x1520.png)

更有意思的是厂商选择性汇报。

SemiAnalysis 指出，OpenAI 在 GPT-5.4 发布时几乎没怎么放 benchmark，也没和 Anthropic 模型正面对比；到了 GPT-5.5，又把 Claude 和 Gemini 放回对比表。

这背后的潜台词很直白：分数好看的时候，benchmark 是科学；分数难看的时候，benchmark 就不重要。

> **主笔吐槽/点评：** 这套操作大家应该很熟。考试考得好，就说分数代表能力；考试考砸了，就说素质教育不能唯分数论。AI 公司也是人办的，公司会融资，融资要故事，故事需要图表。

SemiAnalysis 还提出一个反直觉观点：很多人以为用同一套工具链测试模型才公平，但现在工具链本身就是产品的一部分。

用户真正关心的不是裸模型 GPT-5.5 vs Opus 4.7，而是 **Codex vs Claude Code**。

因为 prompt caching、工具调用方式、输入输出比例、上下文检索策略，都会直接影响任务成本和成功率。

![Benchmark 与 harness 对比图](https://substackcdn.com/image/fetch/$s_!Iu7W!,w_1456,c_limit,f_auto,q_auto:good,fl_progressive:steep/https%3A%2F%2Fsubstack-post-media.s3.amazonaws.com%2Fpublic%2Fimages%2F67cab2de-bb45-4356-a045-8aa70ca5ddf2_1308x1020.png)

## 六、谁会赢？别只盯模型，要看完整产品

结合文章和视频解读，目前 AI 编程助手的格局可以粗略概括为：

**Anthropic 和 OpenAI 是第一梯队。**

Anthropic 靠 Claude Code 抢到了大量高价值开发者工作流，API 收入质量也更高。OpenAI 则靠 GPT-5.5/Codex 重新回到前沿，并且拥有更强的分发、品牌和算力故事。

**DeepSeek 是最重要的开源变量。**

它会继续压低成本、推动生态、给闭源模型施压，但短期还不像是高端 agentic coding 工作流的主导者。

**封装型创业公司会越来越难。**

如果一个产品只是把别人的模型包一层 UI，毛利率和护城河都会很尴尬。真正有价值的，是能把模型、上下文、工具调用、代码索引、权限、安全、部署和团队协作整合成稳定工作流的产品。

对普通开发者和科研工作者来说，我建议把选择标准从“哪个模型最强”改成下面五个问题：

1. 它能不能读懂我的真实代码库，而不是只会写 demo？
2. 它完成一个任务的总成本是多少，包括 token、等待和返工？
3. 它是否会主动验证，而不是自信地生成一堆错代码？
4. 它的工具链是否覆盖我的 IDE、CLI、远程环境和移动场景？
5. 它在我所在领域的上下文里是否稳定，比如科研代码、数据分析、可视化和文档维护？

对于我们做计算生物学、科研软件和 eGPS 这类平台的人来说，这个判断尤其现实。

科研代码最大的麻烦，不是写一个函数，而是理解旧脚本、数据格式、隐藏假设、图表流程、参数来源和论文叙事。一个 AI coding agent 如果只会“补全代码”，价值有限；如果它能读懂项目结构、追踪数据流、发现分析漏洞、解释结果图，那才是真正改变科研开发工作流。

## 结语：AI 编程战争不是模型奥数，是工程系统战

SemiAnalysis 这篇文章真正有价值的地方，不是告诉你今天该买哪家会员，而是把 AI 编程竞争的评价体系从“跑分崇拜”拉回了工程现实。

未来的赢家，大概率不是某个单点最强模型，而是那个能同时做到以下几点的体系：

- 模型足够聪明；
- token 使用足够高效；
- 工具链足够完整；
- 上下文管理足够稳；
- 成本账单足够可控；
- 最重要的是，能真正嵌入开发者每天的工作流。

所以，别再问“哪个 AI 最会写代码”。

更好的问题是：**哪个 AI 能在我的真实项目里，用最少返工、最低总成本、最短等待时间，把事情做完？**

这个问题，才是 AI coding agents 下一阶段的主战场。

  ---创作团队

  - 📝 设想与原始材料准备：沧浪之水v
  - ✍️ 内容撰写：Codex（GPT-5.5）
  - 🔍 智能审核：Claude Code
  - ✅ 人工审核：沧浪之水v
  - 🚀 最终校验与发布：沧浪之水v
  ---