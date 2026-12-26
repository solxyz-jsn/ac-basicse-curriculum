. ../lib.sh
quiet terraform apply -input=false -var-file=envs/stg.tfvars -var=db_password=Himitsu-123
run terraform state show terraform_data.db
run sh -c 'grep -m 1 Himitsu terraform.tfstate'
