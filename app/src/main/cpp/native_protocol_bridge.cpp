#include <jni.h>
#include <string>
#include <utility>
#include <vector>

#include "IRac.h"
#include "IRutils.h"

namespace {

stdAc::opmode_t modeFromJava(jint mode) {
  switch (mode) {
    case 1: return stdAc::opmode_t::kCool;
    case 2: return stdAc::opmode_t::kDry;
    case 3: return stdAc::opmode_t::kHeat;
    case 4: return stdAc::opmode_t::kFan;
    default: return stdAc::opmode_t::kAuto;
  }
}

stdAc::fanspeed_t fanFromJava(jint fan) {
  switch (fan) {
    case 1: return stdAc::fanspeed_t::kMin;
    case 2: return stdAc::fanspeed_t::kLow;
    case 3: return stdAc::fanspeed_t::kMedium;
    case 4: return stdAc::fanspeed_t::kHigh;
    case 5: return stdAc::fanspeed_t::kMax;
    case 6: return stdAc::fanspeed_t::kMin;
    default: return stdAc::fanspeed_t::kAuto;
  }
}

int carrierFor(decode_type_t protocol) {
  switch (protocol) {
    case DAIKIN2:
    case DAIKIN312:
    case PANASONIC_AC:
      return 36700;
    default:
      return 38000;
  }
}

std::vector<std::pair<int, std::string>> modelsFor(decode_type_t protocol) {
  switch (protocol) {
    case FUJITSU_AC: return {{1, "ARRAH2E"}, {2, "ARDB1"},
        {3, "ARREB1E"}, {4, "ARJW2"}, {5, "ARRY4"}, {6, "ARREW4E"}};
    case GREE: return {{1, "YAW1F"}, {2, "YBOFB"}, {3, "YX1FSF"}};
    case HAIER_AC176: return {{1, "V9014557 A"}, {2, "V9014557 B"}};
    case HITACHI_AC1: return {{1, "R-LT0541-HTA A"}, {2, "R-LT0541-HTA B"}};
    case MIRAGE: return {{1, "KKG9A-C1"}, {2, "KKG29A-C1"}};
    case PANASONIC_AC: return {{1, "LKE"}, {2, "NKE"}, {3, "DKE"},
        {4, "JKE"}, {5, "CKP"}, {6, "RKR"}};
    case SHARP_AC: return {{1, "A907"}, {2, "A705"}, {3, "A903"}};
    case TCL112AC: return {{1, "TAC09CHSD"}, {2, "GZ055BE1"}};
    case VOLTAS: return {{0, "Full Function"}, {1, "122LZF"}};
    case WHIRLPOOL_AC: return {{1, "DG11J13A"}, {2, "DG11J191"}};
    case KELON168: return {{1, "DG11R2-01"}};
    case LG: return {{1, "GE6711AR2853M"}, {5, "LG6711A20083V"}};
    case LG2: return {{2, "AKB75215403"}, {3, "AKB74955603"},
        {4, "AKB73757604"}};
    case ARGO: return {{1, "SAC-WREM2"}, {2, "SAC-WREM3"}};
    case TOSHIBA_AC: return {{0, "Generic A"}, {1, "Generic B"}};
    default: return {{-1, "Default"}};
  }
}

}  // namespace

extern "C" JNIEXPORT jobjectArray JNICALL
Java_app_smartremote_timer_ir_NativeProtocolBridge_nativeListProtocols(
    JNIEnv* env, jclass) {
  std::vector<std::string> entries;
  for (int value = 0; value <= static_cast<int>(kLastDecodeType); value++) {
    decode_type_t protocol = static_cast<decode_type_t>(value);
    if (!IRac::isProtocolSupported(protocol)) continue;
    // Some protocol families require a specific model or command type. Only
    // advertise entries that can produce a complete default control frame;
    // explicit model variants are added separately by the Java registry.
    for (const auto& model : modelsFor(protocol)) {
      IRac probe(kGpioUnused);
      probe.resetTiming();
      bool usable = probe.sendAc(protocol, model.first, true,
          stdAc::opmode_t::kCool, 26.0f, true, stdAc::fanspeed_t::kAuto,
          stdAc::swingv_t::kOff, stdAc::swingh_t::kOff,
          false, false, false, false, false, false, false, -1, -1);
      if (!usable || probe.getTiming().empty()) continue;
      entries.push_back(std::to_string(value) + "|" + typeToString(protocol)
          + "|" + std::to_string(model.first) + "|" + model.second);
    }
  }
  jclass stringClass = env->FindClass("java/lang/String");
  jobjectArray result = env->NewObjectArray(entries.size(), stringClass, nullptr);
  for (size_t i = 0; i < entries.size(); i++) {
    env->SetObjectArrayElement(result, i, env->NewStringUTF(entries[i].c_str()));
  }
  return result;
}

extern "C" JNIEXPORT jintArray JNICALL
Java_app_smartremote_timer_ir_NativeProtocolBridge_nativeEncode(
    JNIEnv* env, jclass, jint protocolValue, jint model,
    jboolean power, jint mode, jfloat degrees, jint fan,
    jboolean swingVertical, jboolean swingHorizontal,
    jboolean quiet, jboolean turbo, jboolean econo,
    jboolean light, jboolean filter, jboolean clean) {
  decode_type_t protocol = static_cast<decode_type_t>(protocolValue);
  if (!IRac::isProtocolSupported(protocol)) return nullptr;

  IRac ac(kGpioUnused);
  ac.resetTiming();
  bool success = ac.sendAc(
      protocol, static_cast<int16_t>(model), power,
      modeFromJava(mode), degrees, true, fanFromJava(fan),
      swingVertical ? stdAc::swingv_t::kAuto : stdAc::swingv_t::kOff,
      swingHorizontal ? stdAc::swingh_t::kAuto : stdAc::swingh_t::kOff,
      quiet, turbo, econo, light, filter, clean, false, -1, -1);
  if (!success) return nullptr;

  std::vector<int> timing = ac.getTiming();
  if (timing.empty()) return nullptr;
  if ((timing.size() & 1U) != 0) timing.push_back(100000);

  jintArray result = env->NewIntArray(timing.size() + 1);
  if (result == nullptr) return nullptr;
  std::vector<jint> values(timing.size() + 1);
  values[0] = carrierFor(protocol);
  for (size_t i = 0; i < timing.size(); i++) values[i + 1] = timing[i];
  env->SetIntArrayRegion(result, 0, values.size(), values.data());
  return result;
}
