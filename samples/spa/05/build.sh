#!/usr/bin/env bash
# ビルドの前後で、何が変わるかを見る
cd "$(dirname "$0")"
ROOT=$(cd ../../.. && pwd)
T=$(cd "$(mktemp -d)" && pwd -P); trap 'rm -rf "$T"' EXIT   # 実際の場所にそろえる(macOS では /var が別名)
vite() { "$ROOT/node_modules/.bin/vite" "$@"; }

echo "# 書いたファイル $(find ../src -type f | wc -l | tr -d ' ') 個が、まとめられる"
vite build .. --outDir "$T/a" --emptyOutDir --logLevel error || exit 1
names() { (cd "$1/assets" && ls | grep '^main\|^OrderList\|^OrderNew\|^OrderDetail' | grep 'js$'); }
names "$T/a" | sed 's/-[A-Za-z0-9_-]\{8\}\.js/-(中身から決まる文字).js/; s/^/  /'

echo; echo "# 登録の画面だけを直して、もう一度ビルドする"
cp -R ../src ../lab ../index.html ../vite.config.js "$T/"; mkdir "$T/work"; mv "$T/src" "$T/lab" "$T/index.html" "$T/vite.config.js" "$T/work/"
ln -s "$ROOT/node_modules" "$T/work/node_modules"
vite build "$T/work" --config "$T/work/vite.config.js" --outDir "$T/b" --emptyOutDir --logLevel error || exit 1
sed -i.bak 's/受注の登録/受注の新規登録/' "$T/work/src/pages/OrderNew.vue"
vite build "$T/work" --config "$T/work/vite.config.js" --outDir "$T/c" --emptyOutDir --logLevel error || exit 1
for p in OrderList OrderNew OrderDetail; do
  [ "$(names "$T/b" | grep "^$p-")" = "$(names "$T/c" | grep "^$p-")" ] && echo "  $p: 名前は同じ" || echo "  $p: 名前が変わった"
done

echo; echo "# 環境変数は、どこまで出ていくか"
printf 'VITE_API_KEY=himitsu-1\nDB_PASSWORD=himitsu-2\n' > "$T/work/.env"
echo 'console.log(import.meta.env.VITE_API_KEY, import.meta.env.DB_PASSWORD)' >> "$T/work/src/main.ts"
vite build "$T/work" --config "$T/work/vite.config.js" --outDir "$T/d" --emptyOutDir --logLevel error || exit 1
for v in himitsu-1:VITE_API_KEY himitsu-2:DB_PASSWORD; do
  grep -rq "${v%%:*}" "$T/d/assets" && echo "  ${v#*:} の値が、配るファイルに書かれている" || echo "  ${v#*:} の値は、入っていない"
done

echo; echo "# 型の間違いがあっても、ビルドは通るか"
echo 'const n: number = "文字"; console.log(n)' >> "$T/work/src/main.ts"
vite build "$T/work" --config "$T/work/vite.config.js" --outDir "$T/e" --emptyOutDir --logLevel error && echo "  通った(型は調べていない)"
