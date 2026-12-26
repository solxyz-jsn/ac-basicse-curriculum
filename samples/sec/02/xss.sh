#!/usr/bin/env bash
# 検索の言葉に、HTML のタグを入れる
. ../lib.sh

call -G --data-urlencode "q=<script>alert(1)</script>" $URL/bad/hello
call -G --data-urlencode "q=<script>alert(1)</script>" $URL/good/hello
