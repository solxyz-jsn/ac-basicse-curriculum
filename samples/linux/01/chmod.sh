#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
quiet 'printf "#!/usr/bin/env bash\necho こんにちは\n" > hello.sh; chmod 644 hello.sh'
ap 'ls -l hello.sh'
ap './hello.sh'
ap 'chmod u+x hello.sh'
ap 'ls -l hello.sh'
ap './hello.sh'
ap 'chmod 640 hello.sh'
ap 'ls -l hello.sh'
quiet 'rm hello.sh'
