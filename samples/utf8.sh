# 日本語が出る設定を選ぶ。各サンプルの .sh が読み込む
# Mac には en_US.UTF-8 があり、WSL の Ubuntu には、はじめは C.UTF-8 しかない。ない方を選ぶと、Java の日本語の出力が ??? になる
if [ -z "${LC_ALL:-}" ]; then
  if locale -a 2> /dev/null | grep -qiE '^en_US\.utf-?8$'; then LC_ALL=en_US.UTF-8; else LC_ALL=C.UTF-8; fi
fi
export LC_ALL
