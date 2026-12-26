. ../../spring-core/lib.sh
start_app
call -G --data-urlencode 'name=<script>alert(1)</script>' "$URL/escape"
