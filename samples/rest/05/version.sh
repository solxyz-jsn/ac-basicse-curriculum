. ../lib.sh
curl -si "$URL/v1/customers/C01" | tr -d '\r' | grep 'HTTP\|Sunset\|{'; echo
curl -si "$URL/v2/customers/C01" | tr -d '\r' | grep 'HTTP\|{'; echo
