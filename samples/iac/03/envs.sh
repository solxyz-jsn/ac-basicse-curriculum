. ../lib.sh
# 値を渡し忘れて質問で止まらないように -input=false を付ける
run terraform plan -input=false -var-file=envs/bad.tfvars -var=db_password=dummy
run terraform apply -input=false -var-file=envs/prod.tfvars -var=db_password=dummy
run cat out/app-prod.conf
