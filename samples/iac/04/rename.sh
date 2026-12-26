. ../lib.sh
quiet terraform apply
# コードの中の名前だけを、分かりやすく変える
run sh -c "sed -i 's/orders_db/main_db/' main.tf"
run terraform plan
# 「名前が変わっただけ」だと教える
run sh -c 'printf "\nmoved {\n  from = terraform_data.orders_db\n  to   = terraform_data.main_db\n}\n" >> main.tf'
run terraform plan
