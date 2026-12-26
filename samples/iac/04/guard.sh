. ../lib.sh
quiet terraform apply
judge() {
  quiet terraform plan -out=change.tfplan
  echo "\$ terraform show -json change.tfplan | node check-plan.mjs"
  in_box terraform show -json change.tfplan | node check-plan.mjs
  echo "終了コード: $?"
  echo
}
run sh -c "sed -i 's/count    = 3/count    = 4/' main.tf"
judge
run sh -c "sed -i 's/encrypted=false/encrypted=true/' main.tf"
judge
