# Terraform を、コンテナの中で動かす。各レッスンの <名前>.sh が読み込む
# 作業は work/<レッスン>-<名前>/ に写したものの上で行い、毎回まっさらな状態から始める
IMAGE=hashicorp/terraform:1.14
LOCAL_VERSION=2.5.3
IAC=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
SRC=$(pwd)
WORK=$IAC/work/$(basename "$SRC")-$(basename "$0" .sh)
MIRROR=$IAC/work/mirror

# プロバイダー(部品)を 1 回だけ取得し、ハッシュ値を確かめて置いておく
case $(uname -m) in arm64|aarch64) ARCH=arm64 ;; *) ARCH=amd64 ;; esac
ZIP=terraform-provider-local_${LOCAL_VERSION}_linux_$ARCH.zip
DIR=$MIRROR/registry.terraform.io/hashicorp/local
if [ ! -f "$DIR/$ZIP" ]; then
  mkdir -p "$DIR"
  base=https://releases.hashicorp.com/terraform-provider-local/$LOCAL_VERSION
  curl -sfL -o "$DIR/$ZIP.tmp" "$base/$ZIP" || exit 1
  want=$(curl -sfL "$base/terraform-provider-local_${LOCAL_VERSION}_SHA256SUMS" | awk -v f="$ZIP" '$2 == f { print $1 }')
  got=$( (sha256sum "$DIR/$ZIP.tmp" 2> /dev/null || shasum -a 256 "$DIR/$ZIP.tmp") | cut -d' ' -f1)
  [ -n "$want" ] && [ "$want" = "$got" ] || { echo "プロバイダーのハッシュ値が違う"; exit 1; }
  mv "$DIR/$ZIP.tmp" "$DIR/$ZIP"
fi
printf 'provider_installation {\n  filesystem_mirror {\n    path = "/mirror"\n  }\n}\n' > "$MIRROR/terraformrc"

rm -rf "$WORK"; mkdir -p "$WORK"
cp -r "$SRC"/. "$WORK"/
cd "$WORK" || exit 1

in_box() {
  docker run --rm -i -u "$(id -u):$(id -g)" -v "$WORK:/work" -v "$MIRROR:/mirror:ro" -w /work \
    -e HOME=/tmp -e TF_CLI_CONFIG_FILE=/mirror/terraformrc -e TF_IN_AUTOMATION=1 -e CHECKPOINT_DISABLE=1 \
    --entrypoint "$1" $IMAGE "${@:2}"
}

# apply の確認の質問を省き、色を消す。ハッシュ値や権限など、読まなくてよい行は省く
# は、出力の順番を毎回同じにするため。ふだんは付けない
tf() {
  local sub=$1; shift
  case $sub in
    plan) set -- -no-color "$@" ;;
    apply) set -- -no-color -auto-approve "$@" ;;
    validate) set -- -no-color "$@" ;;
  esac
  # エラーは、計画の後にまとめて出す
  { in_box terraform "$sub" "$@" 2> "$WORK/.err"; cat "$WORK/.err"; } | grep -vE '^ +[+~-]? *(content_(base64|md5|sha)|directory_permission|file_permission)|^ +[+~-]? *[a-z_]+ += .*\(known after apply\)$|: Refreshing state|^ +# \(.* unchanged .* hidden\)' \
    | sed -E 's/after [0-9]+s/after 0s/; s/ \[id=[^]]*\]//; s/[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}/(毎回変わる ID)/; s/ +$//'
}

exec_one() {
  if [ "$1" = terraform ]; then shift; tf "$@"; else in_box "$@" 2>&1; fi
}

# コマンドと、その出力を見せる
run() {
  local shown="$*"
  [ "$1" = sh ] && shown=$3
  echo "\$ $shown"
  exec_one "$@"
  echo
}

quiet() { exec_one "$@" > /dev/null; }

in_box terraform init -no-color > /dev/null || exit 1
