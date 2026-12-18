# 1.99-multi

- 提高 98260 引擎 selinux 阶段的可靠性：
  - Timer：启动时把过小的 ftrace per-CPU 缓冲区申请到 8MB（被限制则降到 4MB）；
    延长 spray 时长并降低节奏（SPRAY_POST 10000→20000、间隔 50→80us），
    减少事件被 trace 环覆盖导致 free/hit 看不到的情况。
  - Shark k66118：为 gb1422e39c313 构建启用已有的 reliability 模式
    （大 trace 环、split discovery、spray drip），并重新编译 libk66118.so。
  - 重新编译 Timer 二进制（其他机型同时受益）。
