# 練習環境の外の名前を聞かれたときの DNS。どの名前にも「そんな名前はない」(NXDOMAIN)と答える
# 外の DNS に聞くと、つながり具合で答えが変わるので、練習環境の中で答える
# 答え = 問い合わせの番号(2 バイト)+ 応答の印と NXDOMAIN(2 バイト)+ 問い合わせの残りをそのまま
q=$(mktemp)
dd bs=512 count=1 of="$q" 2> /dev/null
{ head -c 2 "$q"; printf '\201\203'; tail -c +5 "$q"; } > "$q.a"
dd bs=512 count=1 if="$q.a" 2> /dev/null
rm "$q" "$q.a"
