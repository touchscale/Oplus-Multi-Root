# 1.40-multi

- Timer 等待时间从 120 秒延长到 360 秒，每 30 秒输出一次进度。
- 结束条件改为识别真实阶段标记：KSU_LOADED、KSU_MISSING、child report、
  su works via、no working su、base calibration failed、cred leak failed。
- 之前 120 秒截断会让仍在 plant 阶段的运行被误判为失败。
