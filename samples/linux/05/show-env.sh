#!/usr/bin/env bash
# どんな環境で動いているかを書き出す
echo "利用者: $(whoami)"
echo "場所:   $(pwd)"
echo "PATH:   $PATH"
echo "LANG:   ${LANG:-(なし)}"
