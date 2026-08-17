# 智能遥控定时版协议覆盖审计

此表区分“实体空调型号”“红外编码模型”和“协议族”。同一套协议通常被许多实体机型号、遥控器甚至贴牌品牌共同使用，所以候选数不等于该品牌的产品数量。

## 2.0.0-alpha.1（Git 标签已封存）

纯 Java 第一轮候选：大金 11、格力 3、松下 6、三菱电机 3、TCL 2；美的、海尔、海信、奥克斯、日立各 1。

## 2.1.0-alpha.1 完整上游引擎

- 将锁定的 IRremoteESP8266 上游 `IRac` 引擎整体编译为 Android JNI 原生库，不再逐个把 C++ 编码器手写翻译成 Java。
- 上游 `IRac::isProtocolSupported()` 当前包含 **66 个可发送空调协议类型**。
- APK 同时包含 `arm64-v8a` 和 `armeabi-v7a` 原生库。
- App 启动时对每个协议/模型生成一条 26°C 制冷默认帧；只有成功生成非空红外时序的候选才进入品牌列表。
- 已显式展开上游模型枚举：格力 3、富士通 6、松下 6、LG 5、夏普 3，以及 Haier176、Hitachi AC1、Mirage、TCL、Voltas、Whirlpool、Argo、Toshiba 等模型差异。
- 既有、已经回归测试过的 Java 编码器继续保留并优先使用；原生目录不会重复展示同一协议/模型。

### 已编译的 66 个上游 IRac 协议类型

AIRTON、AIRWELL、AMCOR、ARGO、BOSCH144、CARRIER_AC64、COOLIX、CORONA_AC、DAIKIN、DAIKIN128、DAIKIN152、DAIKIN160、DAIKIN176、DAIKIN2、DAIKIN216、DAIKIN312、DAIKIN64、DELONGHI_AC、ECOCLIM、ELECTRA_AC、EUROM、FUJITSU_AC、GOODWEATHER、GREE、HAIER_AC、HAIER_AC_YRW02、HAIER_AC160、HAIER_AC176、HITACHI_AC、HITACHI_AC1、HITACHI_AC264、HITACHI_AC296、HITACHI_AC344、HITACHI_AC424、KELON、KELVINATOR、LG、LG2、MIDEA、MIRAGE、MITSUBISHI_AC、MITSUBISHI_HEAVY_88、MITSUBISHI_HEAVY_152、MITSUBISHI112、MITSUBISHI136、NEOCLIMA、PANASONIC_AC、PANASONIC_AC32、RHOSS、SAMSUNG_AC、SANYO_AC、SANYO_AC88、SHARP_AC、TCL112AC、TECHNIBEL_AC、TECO、TEKNOPOINT、TOSHIBA_AC、TRANSCOLD、TROTEC、TROTEC_3550、TRUMA、VESTEL_AC、VOLTAS、WHIRLPOOL_AC、YORK。

## 格力为什么是 3 个

上游当前明确区分的格力编码模型就是 YAW1F、YBOFB、YX1FSF。它们覆盖的实体设备远多于三款，例如上游注释还列有 YBOFB2、YAPOF3、YAA1FBF、YB1F2F、YAN1F1、YX1F2F 等遥控器或设备，但这些名称共享三种编码模型之一，重复列成候选只会让用户反复发送相同协议。

## 2.1.0-alpha.2 品牌多对多映射

品牌测试列表不再按“一个协议只属于一个品牌”分组。映射由锁定上游的 `SupportedProtocols.md` 生成，并补充协议头文件明确记录的贴牌关系。同一个编码器可以同时出现在多个品牌中，但同一品牌内部按协议 ID 去重。

例如美的会测试原生 MIDEA 和共享 COOLIX；格力除了三种 GREE 编码模型，还会测试上游记录由格力设备使用的 KELVINATOR。COOLIX 也会同时出现在 Beko、Airwell、Bosch、Comfee、Kaysun、Toshiba 等对应品牌中。

## 验证边界

“成功编译、默认帧生成成功”证明编码器在软件层可用，不等于所有实体空调都已现场确认。添加遥控器时仍需逐候选实机匹配。原生引擎直接使用上游状态映射、校验与发送时序，避免 Java 人工翻译遗漏；已经确认的大金 176-bit Java 候选仍作为稳定回退保留。
