# 2.17-multi

- 修复蓝奏云下载"蓝奏文件页解析失败"：
  文件页不再提供旧的 var urlpt / var link，而是用
  link.href = '/tp/<id>?webtp=...'。
  现在解析文件页的 /tp/ 路径，再解析 /tp/ 页中的
  vkjxld + hyggid + lanosso 组合，并跟随到最终
  window.location.href / *.apk 直链；旧 urlpt/link 页面仍兼容。
