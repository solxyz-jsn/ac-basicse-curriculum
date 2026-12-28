# 前任者が書いたコード。検証環境と本番で、同じものをコピーして使っている
terraform {
  required_providers {
    local = {
      source = "hashicorp/local"
    }
  }
}

variable "ap_servers" {
  type    = list(string)
  default = ["ap1", "ap2", "ap3"]
}

resource "local_file" "ap" {
  count    = length(var.ap_servers)
  filename = "servers/${count.index}.conf"
  content  = "name=${var.ap_servers[count.index]}\nport=8080\n"
}

resource "terraform_data" "db" {
  input = {
    name     = "orders-prod"
    password = "Orders#2024"
  }
}
