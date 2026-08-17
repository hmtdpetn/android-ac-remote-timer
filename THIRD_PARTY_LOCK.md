# 第三方源码锁定

智能遥控定时版的空调协议依据本地 `third_party/IRremoteESP8266` 检出内容移植。

每次更新上游或生成正式版本时，必须在此记录：

- 上游仓库地址：https://github.com/crankyoldgit/IRremoteESP8266
- 上游提交：`afd438783aaecf5ee0c046a971b5de092318fd5b`
- 协议覆盖审计：`PROTOCOL_COVERAGE.md`
- 第三方许可：`THIRD_PARTY_NOTICES.md`

该提交对应当前用于协议移植和审计的上游源码。更新上游前必须先创建新的项目 Git 分支或标签，并重新执行协议回归测试。
