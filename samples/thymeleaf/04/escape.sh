. ../../spring-core/lib.sh
ARCHIVE=target/app.war
start_app
call -G --data-urlencode 'name=<script>alert(1)</script>' "$URL/escape"
