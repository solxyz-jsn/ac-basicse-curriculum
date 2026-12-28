. ../lib.sh
quiet terraform apply
# 容量を増やす
run sh -c "sed -i 's/size_gb = 100/size_gb = 200/' main.tf"
run terraform plan
# 暗号化を有効にする
run sh -c "sed -i 's/encrypted=false/encrypted=true/' main.tf"
run terraform plan
