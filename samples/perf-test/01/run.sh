#!/usr/bin/env bash
# App.java を起動し、JMeter で負荷をかけ、結果を目標と比べる。JMeter は work/ に置く(初回だけ取得する)
cd "$(dirname "$0")"
VERSION=5.6.3
SHA512=5978a1a35edb5a7d428e270564ff49d2b1b257a65e17a759d259a9283fc17093e522fe46f474a043864aea6910683486340706d745fcdf3db1505fd71e689083
JMETER=work/apache-jmeter-$VERSION
if [ ! -d "$JMETER" ]; then
  mkdir -p work
  curl -fsSL -o work/jmeter.tgz "https://archive.apache.org/dist/jmeter/binaries/apache-jmeter-$VERSION.tgz" || exit 1
  actual=$( (sha512sum work/jmeter.tgz 2> /dev/null || shasum -a 512 work/jmeter.tgz) | cut -d' ' -f1)
  [ "$actual" = "$SHA512" ] || { echo "ダウンロードしたファイルが違う"; exit 1; }
  tar xzf work/jmeter.tgz -C work && rm work/jmeter.tgz
fi

java -Dstdout.encoding=UTF-8 App.java & app=$!
trap 'kill $app 2> /dev/null' EXIT
for _ in $(seq 60); do curl -s -o /dev/null http://127.0.0.1:18098/ && break; sleep 0.2; done

rm -f work/result.jtl
# -n: 画面を出さない。負荷をかけるときは、必ずこちらを使う
"$JMETER/bin/jmeter" -n -t orders.jmx -l work/result.jtl -j work/jmeter.log > work/console.txt 2>&1 || { cat work/console.txt; exit 1; }
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 Summary.java work/result.jtl
