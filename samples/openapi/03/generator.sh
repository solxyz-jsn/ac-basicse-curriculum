# openapi-generator を work/ に置く(約 30 MB)。gen.sh が読み込む
VERSION=7.29.0
SHA1=b2f2dabcc69dd8c0cc8258fecee15025623844c4
JAR=$PWD/work/openapi-generator-cli-$VERSION.jar
if [ ! -f "$JAR" ]; then
  mkdir -p work
  curl -fsSL -o "$JAR.part" "https://repo1.maven.org/maven2/org/openapitools/openapi-generator-cli/$VERSION/openapi-generator-cli-$VERSION.jar" || exit 1
  actual=$( (sha1sum "$JAR.part" 2> /dev/null || shasum "$JAR.part") | cut -d' ' -f1)
  [ "$actual" = "$SHA1" ] || { echo "ダウンロードしたファイルが違う"; exit 1; }
  mv "$JAR.part" "$JAR"
fi
generate() { java -jar "$JAR" generate "$@" > work/gen.log 2>&1 || { tail -20 work/gen.log; exit 1; }; }
