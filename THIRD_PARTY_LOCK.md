# 第三方源码锁定

智能遥控定时版的空调协议依据本地 `third_party/IRremoteESP8266` 检出内容移植。

每次更新上游或生成正式版本时，必须在此记录：

- 上游仓库地址：https://github.com/crankyoldgit/IRremoteESP8266
- 上游提交：`afd438783aaecf5ee0c046a971b5de092318fd5b`
- 协议覆盖审计：`PROTOCOL_COVERAGE.md`
- 第三方许可：`THIRD_PARTY_NOTICES.md`

该提交对应当前用于协议移植和审计的上游源码。更新上游前必须先创建新的项目 Git 分支或标签，并重新执行协议回归测试。

## 离线恢复备份

- Upstream repository: https://github.com/crankyoldgit/IRremoteESP8266
- Locked commit: `afd438783aaecf5ee0c046a971b5de092318fd5b`
- Offline source snapshot: `IRremoteESP8266-afd438783aaecf5ee0c046a971b5de092318fd5b-source.zip`
- SHA-256: `51265610F0F513189EDB74B5DC15AF6FD3983FCEDA8C2B1C397EA0D62DE4A3DE`
- GitHub Release: `v2.1.0-alpha.5`
- Restore path: `third_party/IRremoteESP8266/`

恢复步骤：

1. 从本项目对应的 GitHub Release 下载上述源码 ZIP。
2. 校验 ZIP 的 SHA-256 与本节记录一致。
3. 将 ZIP 解压到项目的 `third_party/` 目录。
4. 确认最终存在 `third_party/IRremoteESP8266/src/IRac.cpp`。
5. 按项目原有的 `build.ps1` 流程构建。

这是当前 APP 所使用的精确第三方源码快照，仅用于灾难恢复，不代表跟踪 IRremoteESP8266 的最新版本。
