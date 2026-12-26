. ../lib.sh
start_app
note "何も書かなくても付く、守りのヘッダー"
echo "\$ curl -si $URL/"
curl -si "$URL/" | tr -d '\r' | grep '^X-\|^Cache-Control\|^Pragma\|^Expires'
