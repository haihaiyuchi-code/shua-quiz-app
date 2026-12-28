# 刷 · Shua Quiz App

离线安卓刷题 App：自己导入题库文件，分科刷题、背诵、错题本、模拟考试。


## 演示

| 首页 / 分科 / 进度 | 刷题 / 问AI解析 | 导入 / 重命名 / 分享 |
|---|---|---|
| ![首页演示](docs/images/demo-home.svg) | ![刷题演示](docs/images/demo-quiz.svg) | ![导入演示](docs/images/demo-import.svg) |

## 功能
- 导入 doc/docx/xls/xlsx/ppt/pptx/pdf/txt/md/csv/rtf/html/json/odt/ods/odp/epub/zip 等文本格式，自动识别题干并过滤难度/知识点等元数据
- 分科、顺序/随机/错题/模拟考试、背诵模式（直接显示答案）
- 每科每模式独立记住进度，题目列表预览点选跳转
- 答对绿色、答错红色，百分制成绩
- 问自带 AI 解析（按手机品牌识别小爱/小艺/小布/蓝心等，不同话术）、问豆包、问 DeepSeek，专业解析+大白话+考点+口诀
- 分享题库给朋友（文件/链接导入），导入自动去重，导入前可重命名科目
- 底部导航始终可见，关闭双指缩放
- 加粗选项判答案、答案表/括号答案识别；没答案可自带AI/豆包/DeepSeek三选一判答案
- 单选/多选/判断题型标签，多选可多选确认；判断题 A.正确 B.错误
- 同行/无标点/数字选项自动拆分，旧题启动自动修复
- 极简黑白高级感 UI，题目列表在右上角，底部导航，小馒头陪刷

## 构建
原生 Android（WebView + Java），无第三方依赖。用 Android SDK 的 aapt2/javac/d8/zipalign/apksigner 手工打包，或导入 Android Studio 自行配置签名。
签名 keystore 不随仓库提供，请生成自己的 keystore。

## 隐私
题库、错题、进度只存本机。联网权限仅用于下载 https 题库链接。

## License
MIT
