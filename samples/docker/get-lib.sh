# PostgreSQL の JDBC ドライバーを app/lib に置く(約 1 MB)
d=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/app/lib
V=42.7.15
if [ ! -f "$d/postgresql.jar" ]; then
  mkdir -p "$d"
  m=$HOME/.m2/repository/org/postgresql/postgresql/$V/postgresql-$V.jar
  if [ -f "$m" ]; then cp "$m" "$d/postgresql.jar"
  else curl -fsSL -o "$d/postgresql.jar" "https://repo1.maven.org/maven2/org/postgresql/postgresql/$V/postgresql-$V.jar" || exit 1; fi
fi
