# 1.48-multi

- 模块加载成功但 su 尚未生成时，App 会自动拉起所选管理器，并每 2 秒检查一次 su，最长等待 60 秒。
- 已加载的印记包括 KSU_LOADED、loaded rc=0、[+] ksu ready、modules=1、ladder ok=1。
- 成功后仍会执行 su -c id 验证，拿到 uid=0 才标记成功。
