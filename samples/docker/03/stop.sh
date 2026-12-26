#!/usr/bin/env bash
# 「終わってください」が、アプリに届くか。書き方の違いを比べる
cd "$(dirname "$0")"
. ../get-lib.sh
T=$(mktemp -d)
trap 'docker rm -f docker-lab-stop > /dev/null 2>&1; docker rmi -f docker-lab:exec docker-lab:script > /dev/null 2>&1; rm -rf "$T"' EXIT
docker build -q -t docker-lab:exec ../app > /dev/null || exit 1
cat > "$T/Dockerfile" <<'EOF'
FROM docker-lab:exec
COPY start.sh .
CMD ["sh", "start.sh"]
EOF
cp start.sh "$T/"
docker build -q -t docker-lab:script "$T" > /dev/null 2>&1 || exit 1

try() {
  docker run -d --name docker-lab-stop "docker-lab:$1" > /dev/null
  for _ in $(seq 50); do docker logs docker-lab-stop 2>&1 | grep -q 起動した && break; sleep 0.2; done
  echo "1 番の仕事をしているもの: $(docker exec docker-lab-stop cat /proc/1/cmdline | tr '\0' ' ' | cut -c1-24)"
  local s=$(date +%s)
  docker stop -t 10 docker-lab-stop > /dev/null
  local sec=$(($(date +%s) - s))
  [ "$sec" -ge 9 ] && echo "止まるまで: 約 10 秒(待ちきれずに、強制的に止めた)" || echo "止まるまで: 数秒"
  echo "終了コード: $(docker inspect -f '{{.State.ExitCode}}' docker-lab-stop)"
  echo "最後の記録: $(docker logs docker-lab-stop 2>&1 | tail -1)"
  docker rm docker-lab-stop > /dev/null
}
echo '# CMD ["java", "-cp", "classes:lib/*", "App"]'; try exec
echo; echo '# CMD ["sh", "start.sh"](start.sh の中で java を動かす)'; try script
